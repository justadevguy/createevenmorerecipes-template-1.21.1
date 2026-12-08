package com.more_recipes.even_more_recipes.fluids.dip;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.fluids.tier.FluidRowBlock;
import com.more_recipes.even_more_recipes.fluids.tier.RowMachine;
import com.more_recipes.even_more_recipes.logistics_node.LogisticsNodes;
import com.more_recipes.even_more_recipes.ore_processing.ProcessingOutputs;
import com.more_recipes.even_more_recipes.parallel.LaneBasins;
import com.more_recipes.even_more_recipes.parallel.ParallelTier;
import com.more_recipes.even_more_recipes.parallel.routing.LaneRoute;
import com.more_recipes.even_more_recipes.parallel.routing.LaneRoutes;
import com.more_recipes.even_more_recipes.parallel.routing.PackageProcessing;
import com.more_recipes.even_more_recipes.parallel.routing.RouteMark;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.kinetics.belt.behaviour.DirectBeltInputBehaviour;
import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.item.ItemHelper;

import net.createmod.catnip.animation.LerpedFloat;
import net.createmod.catnip.animation.LerpedFloat.Chaser;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Block entity of the Parallel and Routed Dip Tanks (F10c), for the master AND the two lane blocks: each is a whole
 * Dip Tank (own input slot, own output slot, dips one item at a time, belt input and ejection out of the front as the
 * base tank does) and the three share ONE bath, the master's {@value #ROW_CAPACITY} mB tank. They compete for it: a
 * lane waits on Missing Fluid when the bath runs dry. Three items are dipped at once (one per lane).
 * <p>
 * Routed: a package the lane's route accepts goes into the input slot and is dipped item by item (one item per
 * cycle, the loose-item time, no speed bonus); results go back into the package, and the repacked package, addressed
 * by the route, lands in the output slot.
 */
public class DipRowBlockEntity extends SmartBlockEntity implements RowMachine, IHaveGoggleInformation {

    public static final int ROW_CAPACITY = 12000;

    private final ParallelTier tier;
    /** The master's bath (a lane's is unused: it reads {@link #tank()}). */
    private final FluidTank ownTank;
    public final ItemStackHandler inputInv;
    public final ItemStackHandler outputInv;
    private final IFluidHandler fluidHandler = new DipFluids();
    private final IItemHandler allItems = new DipItems(true, true);
    private final IItemHandler inOnly = new DipItems(true, false);
    private final IItemHandler outOnly = new DipItems(false, true);
    /** Client: smoothed fill of the bath (read on the master). */
    public final LerpedFloat fluidLevel = LerpedFloat.linear().startWithValue(0);

    private boolean levelInit;
    private ItemStack dipping = ItemStack.EMPTY;
    private float progress;
    private int time = DippingRecipe.DEFAULT_TIME;
    private DipTankBlockEntity.State state = DipTankBlockEntity.State.IDLE;
    private boolean dirty;
    private LaneRoutes routes;
    private boolean pkgActive;
    private @Nullable Plan plan;

    private record Plan(DippingRecipe recipe) {}

    public DipRowBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState, ParallelTier tier) {
        super(type, pos, blockState);
        this.tier = tier;
        setLazyTickRate(10);
        ownTank = new FluidTank(ROW_CAPACITY, this::isRecipeFluid) {
            @Override
            protected void onContentsChanged() {
                markDirty();
            }
        };
        inputInv = new ItemStackHandler(1) {
            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return canTakeInput(stack);
            }

            @Override
            protected void onContentsChanged(int slot) {
                markDirty();
            }
        };
        outputInv = new ItemStackHandler(1) {
            @Override
            protected void onContentsChanged(int slot) {
                markDirty();
            }
        };
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        behaviours.add(new DirectBeltInputBehaviour(this));
    }

    public ParallelTier tier() {
        return tier;
    }

    // ---- Lanes --------------------------------------------------------------------------------------------------

    private boolean isLane() {
        return getBlockState().getBlock() instanceof FluidRowBlock.Lane<?>;
    }

    private @Nullable DipRowBlockEntity master() {
        if (!isLane())
            return this;
        return level != null && level.getBlockEntity(FluidRowBlock.Lane.masterPos(getBlockState(), worldPosition))
            instanceof DipRowBlockEntity m ? m : null;
    }

    private int laneIndex() {
        return isLane() ? FluidRowBlock.Lane.laneIndex(getBlockState()) : LaneBasins.MIDDLE;
    }

    /** The shared bath: the master's tank. */
    public FluidTank tank() {
        DipRowBlockEntity master = master();
        return master == null ? ownTank : master.ownTank;
    }

    /** The block entity that owns the bath (the renderer draws its fluid and level in every tub). */
    public DipRowBlockEntity tankHolder() {
        DipRowBlockEntity master = master();
        return master == null ? this : master;
    }

    // ---- Recipes ------------------------------------------------------------------------------------------------

    private List<RecipeHolder<DippingRecipe>> recipes() {
        return level.getRecipeManager().getAllRecipesFor(Dips.DIPPING.<SingleRecipeInput, DippingRecipe>getType());
    }

    private boolean isRecipeItem(ItemStack stack) {
        if (level == null || stack.isEmpty())
            return false;
        for (RecipeHolder<DippingRecipe> holder : recipes())
            if (holder.value().matchesItem(stack))
                return true;
        return false;
    }

    private boolean isRecipeFluid(FluidStack stack) {
        if (level == null || stack.isEmpty())
            return false;
        for (RecipeHolder<DippingRecipe> holder : recipes())
            if (holder.value().fluidInput().ingredient().test(stack))
                return true;
        return false;
    }

    private @Nullable DippingRecipe recipeFor(ItemStack stack, boolean needFluid) {
        DippingRecipe any = null;
        FluidStack bath = tank().getFluid();
        for (RecipeHolder<DippingRecipe> holder : recipes()) {
            DippingRecipe recipe = holder.value();
            if (!recipe.matchesItem(stack))
                continue;
            if (recipe.matchesFluid(bath))
                return recipe;
            if (any == null)
                any = recipe;
        }
        return needFluid ? null : any;
    }

    // ---- Public API ---------------------------------------------------------------------------------------------

    public IFluidHandler fluidHandler() {
        return fluidHandler;
    }

    public IItemHandler itemHandler(@Nullable Direction side) {
        if (side == null)
            return allItems;
        return side == getBlockState().getValue(FluidRowBlock.FACING) || side == Direction.DOWN ? outOnly : inOnly;
    }

    public DipTankBlockEntity.State state() {
        return state;
    }

    public ItemStack dipping() {
        return dipping;
    }

    public float dipProgress() {
        return dipping.isEmpty() || time <= 0 ? 0 : Math.min(1, progress / time);
    }

    public int dipTime() {
        return time;
    }

    @Override
    public int comparator() {
        return ItemHandlerHelper.calcRedstoneFromInventory(outputInv);
    }

    @Override
    public ItemInteractionResult useItem(ItemStack stack, Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.isEmpty())
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        ItemStack rest = allItems.insertItem(DipTankBlockEntity.INPUT_SLOT, stack.copy(), false);
        if (rest.getCount() == stack.getCount())
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!player.getAbilities().instabuild)
            stack.setCount(rest.getCount());
        level.playSound(null, worldPosition, SoundEvents.BUCKET_FILL, SoundSource.BLOCKS, 0.3f, 1.4f);
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    public InteractionResult useEmpty(Player player) {
        ItemStack out = outputInv.getStackInSlot(0);
        if (!out.isEmpty()) {
            player.getInventory().placeItemBackInInventory(out.copy());
            outputInv.setStackInSlot(0, ItemStack.EMPTY);
        }
        return InteractionResult.SUCCESS;
    }

    // ---- Packages (Routed) --------------------------------------------------------------------------------------

    private boolean acceptsPackage(ItemStack stack) {
        DipRowBlockEntity master = master();
        return tier.routed() && level != null && master != null && PackageItem.isPackage(stack)
            && PackageProcessing.accepts(stack, master.route(laneIndex()), master.worldPosition, processor());
    }

    private boolean canTakeInput(ItemStack stack) {
        if (PackageItem.isPackage(stack))
            return acceptsPackage(stack);
        return isRecipeItem(stack);
    }

    private PackageProcessing.Processor processor() {
        return new PackageProcessing.Processor() {
            @Override
            public boolean canProcess(ItemStack stack) {
                return recipeFor(stack, false) != null;
            }

            @Override
            public PackageProcessing.Processed process(ItemStack stack) {
                plan = null;
                DippingRecipe recipe = recipeFor(stack, true);
                if (recipe == null)
                    return new PackageProcessing.Processed(List.of(), stack);
                plan = new Plan(recipe);
                return new PackageProcessing.Processed(List.of(recipe.result().copy()), stack.copyWithCount(stack.getCount() - 1));
            }
        };
    }

    private boolean tickPackage() {
        if (!tier.routed())
            return false;
        ItemStack box = inputInv.getStackInSlot(0);
        if (!pkgActive) {
            if (!dipping.isEmpty() || !PackageItem.isPackage(box) || !acceptsPackage(box))
                return false;
            if (!startCycle(box))
                return true;
        }
        if (!PackageItem.isPackage(box)) {
            pkgActive = false;
            dipping = ItemStack.EMPTY;
            progress = 0;
            markDirty();
            return true;
        }
        if (progress < time) {
            progress++;
            setState(DipTankBlockEntity.State.DIPPING);
            if (level.getGameTime() % 10 == 0)
                dirty = true;
            if (progress < time)
                return true;
        }
        if ((state == DipTankBlockEntity.State.MISSING_FLUID || state == DipTankBlockEntity.State.STALLED)
            && level.getGameTime() % 10 != 0)
            return true;
        finishCycle(box);
        return true;
    }

    private boolean startCycle(ItemStack box) {
        DippingRecipe recipe = null;
        ItemStack first = ItemStack.EMPTY;
        for (ItemStack stack : PackageProcessing.contents(box)) {
            if (PackageItem.isPackage(stack))
                continue;
            recipe = recipeFor(stack, false);
            if (recipe != null) {
                first = stack;
                break;
            }
        }
        if (recipe == null) {
            dipping = ItemStack.EMPTY;
            time = 1;
        } else {
            if (!recipe.matchesFluid(tank().getFluid())) {
                setState(DipTankBlockEntity.State.MISSING_FLUID);
                return false;
            }
            dipping = first.copyWithCount(1);
            time = recipe.time();
        }
        progress = 0;
        pkgActive = true;
        markDirty();
        return true;
    }

    private void finishCycle(ItemStack box) {
        DipRowBlockEntity master = master();
        if (master == null)
            return;
        plan = null;
        List<ItemStack> out = PackageProcessing.stroke(box, master.route(laneIndex()), master.worldPosition, processor(), false);
        Plan used = plan;
        plan = null;
        boolean progressPackage = out.size() == 1 && out.get(0).get(LogisticsNodes.ROUTE_MARK.get()) instanceof RouteMark mark
            && !mark.done();
        if (used == null && progressPackage) {
            setState(DipTankBlockEntity.State.MISSING_FLUID);
            return;
        }
        if (!progressPackage && !ProcessingOutputs.itemsFit(outputInv, out)) {
            setState(DipTankBlockEntity.State.STALLED);
            return;
        }
        if (used != null) {
            tank().drain(used.recipe().fluidInput().amount(), IFluidHandler.FluidAction.EXECUTE);
            level.playSound(null, worldPosition, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 0.4f,
                1.2f + level.random.nextFloat() * 0.2f);
        }
        if (progressPackage)
            inputInv.setStackInSlot(0, out.get(0));
        else {
            inputInv.setStackInSlot(0, ItemStack.EMPTY);
            for (ItemStack stack : out)
                ItemHandlerHelper.insertItemStacked(outputInv, stack, false);
        }
        pkgActive = false;
        dipping = ItemStack.EMPTY;
        progress = 0;
        markDirty();
        setState(DipTankBlockEntity.State.IDLE);
    }

    // ---- Processing ---------------------------------------------------------------------------------------------

    private void markDirty() {
        dirty = true;
        setChanged();
    }

    private void setState(DipTankBlockEntity.State value) {
        if (state == value)
            return;
        state = value;
        markDirty();
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null)
            return;
        if (level.isClientSide) {
            fluidLevel.tickChaser();
            if (state == DipTankBlockEntity.State.DIPPING && progress < time)
                progress++;
            return;
        }
        if (dirty && level.getGameTime() % 5 == 0) {
            dirty = false;
            sendData();
        }
        if (!tickPackage())
            tickDipping();
        if (level.getGameTime() % 4 == 0)
            eject();
    }

    private void tickDipping() {
        FluidTank tank = tank();
        if (dipping.isEmpty()) {
            progress = 0;
            ItemStack input = inputInv.getStackInSlot(0);
            if (input.isEmpty() || PackageItem.isPackage(input)) {
                setState(DipTankBlockEntity.State.IDLE);
                return;
            }
            DippingRecipe recipe = recipeFor(input, false);
            if (recipe == null) {
                setState(DipTankBlockEntity.State.IDLE);
                return;
            }
            if (!recipe.matchesFluid(tank.getFluid())) {
                setState(DipTankBlockEntity.State.MISSING_FLUID);
                return;
            }
            dipping = inputInv.extractItem(0, 1, false);
            time = recipe.time();
            markDirty();
        }
        if (pkgActive)
            return;
        DippingRecipe recipe = recipeFor(dipping, false);
        if (recipe == null) {
            if (ItemHandlerHelper.insertItemStacked(outputInv, dipping, true).isEmpty()) {
                ItemHandlerHelper.insertItemStacked(outputInv, dipping, false);
                dipping = ItemStack.EMPTY;
                progress = 0;
                markDirty();
                setState(DipTankBlockEntity.State.IDLE);
            } else
                setState(DipTankBlockEntity.State.STALLED);
            return;
        }
        time = recipe.time();
        if (progress < time) {
            progress++;
            setState(DipTankBlockEntity.State.DIPPING);
            if (level.getGameTime() % 10 == 0)
                dirty = true;
            if (progress < time)
                return;
        }
        if (!recipe.matchesFluid(tank.getFluid())) {
            setState(DipTankBlockEntity.State.MISSING_FLUID);
            return;
        }
        ItemStack result = recipe.result();
        if (!ItemHandlerHelper.insertItemStacked(outputInv, result, true).isEmpty()) {
            setState(DipTankBlockEntity.State.STALLED);
            return;
        }
        tank.drain(recipe.fluidInput().amount(), IFluidHandler.FluidAction.EXECUTE);
        ItemHandlerHelper.insertItemStacked(outputInv, result, false);
        dipping = ItemStack.EMPTY;
        progress = 0;
        level.playSound(null, worldPosition, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 0.4f,
            1.2f + level.random.nextFloat() * 0.2f);
        markDirty();
        setState(DipTankBlockEntity.State.IDLE);
    }

    private void eject() {
        ItemStack out = outputInv.getStackInSlot(0);
        if (out.isEmpty())
            return;
        Direction facing = getBlockState().getValue(FluidRowBlock.FACING);
        BlockPos target = worldPosition.relative(facing);
        IItemHandler handler = level.getCapability(Capabilities.ItemHandler.BLOCK, target, facing.getOpposite());
        if (handler != null) {
            ItemStack rest = ItemHandlerHelper.insertItemStacked(handler, out.copyWithCount(1), false);
            if (rest.isEmpty())
                outputInv.extractItem(0, 1, false);
        } else if (level.getBlockState(target).getCollisionShape(level, target).isEmpty()) {
            Vec3 at = Vec3.atCenterOf(worldPosition).add(facing.getStepX() * 0.6, -0.2, facing.getStepZ() * 0.6);
            ItemEntity entity = new ItemEntity(level, at.x, at.y, at.z, outputInv.extractItem(0, 1, false));
            entity.setDeltaMovement(facing.getStepX() * 0.1, 0.05, facing.getStepZ() * 0.1);
            level.addFreshEntity(entity);
        }
    }

    // ---- Routes -------------------------------------------------------------------------------------------------

    private LaneRoutes routes() {
        if (routes == null)
            routes = new LaneRoutes(LaneBasins.LANES);
        return routes;
    }

    @Override
    public boolean isRouted() {
        return tier.routed();
    }

    @Override
    public int routeCount() {
        return LaneBasins.LANES;
    }

    @Override
    public LaneRoute route(int index) {
        DipRowBlockEntity master = master();
        return master == null ? LaneRoute.EMPTY : master.routes().get(index);
    }

    @Override
    public void setRoute(int index, LaneRoute route) {
        DipRowBlockEntity master = master();
        if (master == null)
            return;
        master.routes().set(index, route);
        master.notifyUpdate();
    }

    // ---- Block entity plumbing ----------------------------------------------------------------------------------

    @Override
    public void invalidate() {
        super.invalidate();
        invalidateCapabilities();
    }

    @Override
    public void destroy() {
        super.destroy();
        ItemHelper.dropContents(level, worldPosition, inputInv);
        ItemHelper.dropContents(level, worldPosition, outputInv);
        if (!dipping.isEmpty() && !pkgActive)
            Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5,
                worldPosition.getZ() + 0.5, dipping);
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.putFloat("Progress", progress);
        compound.putInt("Time", time);
        compound.putInt("State", state.ordinal());
        compound.putBoolean("PackageCycle", pkgActive);
        compound.put("Input", inputInv.serializeNBT(registries));
        compound.put("Output", outputInv.serializeNBT(registries));
        compound.put("Dipping", dipping.saveOptional(registries));
        if (!isLane()) {
            compound.put("Tank", ownTank.writeToNBT(registries, new CompoundTag()));
            routes().write(compound);
        }
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        progress = compound.getFloat("Progress");
        time = Math.max(1, compound.getInt("Time"));
        DipTankBlockEntity.State[] states = DipTankBlockEntity.State.values();
        state = states[Math.floorMod(compound.getInt("State"), states.length)];
        pkgActive = compound.getBoolean("PackageCycle");
        inputInv.deserializeNBT(registries, compound.getCompound("Input"));
        outputInv.deserializeNBT(registries, compound.getCompound("Output"));
        dipping = ItemStack.parseOptional(registries, compound.getCompound("Dipping"));
        if (compound.contains("Tank")) {
            ownTank.readFromNBT(registries, compound.getCompound("Tank"));
            routes().read(compound);
        }
        super.read(compound, registries, clientPacket);
        if (clientPacket && compound.contains("Tank")) {
            float target = ownTank.getFluidAmount() / (float) ownTank.getCapacity();
            if (levelInit)
                fluidLevel.chase(target, 0.3, Chaser.EXP);
            else
                fluidLevel.startWithValue(target);
            levelInit = true;
        }
    }

    // ---- Goggles ------------------------------------------------------------------------------------------------

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        Component status = Component.translatable("createevenmorerecipes.dip_tank.state." + state.name().toLowerCase(),
            Math.round(dipProgress() * 100));
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.dip_tank.state", status))
            .withStyle(switch (state) {
                case DIPPING -> ChatFormatting.AQUA;
                case STALLED, MISSING_FLUID -> ChatFormatting.RED;
                case IDLE -> ChatFormatting.GREEN;
            }));
        if (!dipping.isEmpty())
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.dip_tank.dipping",
                dipping.getHoverName())).withStyle(ChatFormatting.GRAY));
        containedFluidTooltip(tooltip, isPlayerSneaking, fluidHandler);
        return true;
    }

    // ---- Capabilities -------------------------------------------------------------------------------------------

    /** One shared tank: fill only, and only fluids some recipe takes (from any lane of the row). */
    private class DipFluids implements IFluidHandler {

        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public FluidStack getFluidInTank(int index) {
            return tank().getFluid();
        }

        @Override
        public int getTankCapacity(int index) {
            return tank().getCapacity();
        }

        @Override
        public boolean isFluidValid(int index, FluidStack stack) {
            return isRecipeFluid(stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            FluidTank tank = tank();
            if (!isRecipeFluid(resource))
                return 0;
            if (!tank.isEmpty() && !FluidStack.isSameFluidSameComponents(tank.getFluid(), resource))
                return 0;
            return tank.fill(resource, action);
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            FluidTank tank = tank();
            return !tank.isEmpty() && !isRecipeFluid(tank.getFluid()) ? tank.drain(resource, action) : FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            FluidTank tank = tank();
            return !tank.isEmpty() && !isRecipeFluid(tank.getFluid()) ? tank.drain(maxDrain, action) : FluidStack.EMPTY;
        }
    }

    private class DipItems implements IItemHandler {

        private final boolean in;
        private final boolean out;

        DipItems(boolean in, boolean out) {
            this.in = in;
            this.out = out;
        }

        @Override
        public int getSlots() {
            return 2;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return slot == DipTankBlockEntity.INPUT_SLOT ? inputInv.getStackInSlot(0) : outputInv.getStackInSlot(0);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return in && slot == DipTankBlockEntity.INPUT_SLOT ? inputInv.insertItem(0, stack, simulate) : stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (!out || slot != DipTankBlockEntity.OUTPUT_SLOT)
                return ItemStack.EMPTY;
            return outputInv.extractItem(0, amount, simulate);
        }

        @Override
        public int getSlotLimit(int slot) {
            return slot == DipTankBlockEntity.INPUT_SLOT ? inputInv.getSlotLimit(0) : outputInv.getSlotLimit(0);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return in && slot == DipTankBlockEntity.INPUT_SLOT && inputInv.isItemValid(0, stack);
        }
    }
}
