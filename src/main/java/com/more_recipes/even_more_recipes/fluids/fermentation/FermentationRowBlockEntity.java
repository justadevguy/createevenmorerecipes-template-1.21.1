package com.more_recipes.even_more_recipes.fluids.fermentation;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.fluids.tier.FluidRowBlock;
import com.more_recipes.even_more_recipes.fluids.tier.RowMachine;
import com.more_recipes.even_more_recipes.ore_processing.ProcessingOutputs;
import com.more_recipes.even_more_recipes.parallel.LaneBasins;
import com.more_recipes.even_more_recipes.parallel.ParallelTier;
import com.more_recipes.even_more_recipes.parallel.routing.LaneRoute;
import com.more_recipes.even_more_recipes.parallel.routing.LaneRoutes;
import com.more_recipes.even_more_recipes.parallel.routing.PackageProcessing;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.item.ItemHelper;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Block entity of the Parallel and Routed Fermentation Vats (F10c), for the master AND the two lane blocks: each is a
 * whole Vat (own 4 input slots, 9 output slots, own recipe and run, 1 progress per tick) and the three share ONE set of
 * tanks, the master's: 3x the base Vat's (24000 mB inputs, 12000 mB fluid output, 6000 mB gas output). They compete
 * for the shared inputs and the shared output room. A fluid or gas output that doesn't fit stalls the lane.
 * <p>
 * Routed: a package the lane's route accepts goes into the lane's input slots as a whole (opened, only if every
 * stack is a recipe item and all of them fit; a lane takes one package at a time). The lane ferments as usual; once no
 * recipe can use the items it holds any more (fluids are waited for), everything left in its output and input slots
 * is repacked into packages addressed by the route's output address (the package's own if blank), marked done, and put
 * in the output slots. Fluid and gas results stay in the shared tanks.
 */
public class FermentationRowBlockEntity extends SmartBlockEntity implements RowMachine, IHaveGoggleInformation {

    public static final int ROW_FACTOR = 3;
    public static final int INPUT_CAPACITY = FermentationVatBlockEntity.INPUT_CAPACITY * ROW_FACTOR;
    public static final int FLUID_OUT_CAPACITY = FermentationVatBlockEntity.FLUID_OUT_CAPACITY * ROW_FACTOR;
    public static final int GAS_OUT_CAPACITY = FermentationVatBlockEntity.GAS_OUT_CAPACITY * ROW_FACTOR;

    private final ParallelTier tier;
    private final FluidTank[] ownInputs = {tank(INPUT_CAPACITY, true), tank(INPUT_CAPACITY, true)};
    private final FluidTank ownFluidOut = tank(FLUID_OUT_CAPACITY, false);
    private final FluidTank ownGasOut = tank(GAS_OUT_CAPACITY, false);
    public final ItemStackHandler inputInv = new ItemStackHandler(FermentationVatBlockEntity.INPUT_SLOTS) {
        @Override
        protected void onContentsChanged(int slot) {
            recheck = true;
            markDirty();
        }
    };
    public final ItemStackHandler outputInv = new ItemStackHandler(FermentationVatBlockEntity.OUTPUT_SLOTS) {
        @Override
        protected void onContentsChanged(int slot) {
            markDirty();
        }
    };
    private final IFluidHandler fluidHandler = new VatFluids();
    private final IItemHandler itemHandler = new VatItems();

    private float progress;
    private int recipeTime;
    private boolean stalled;
    private boolean running;
    private boolean dirty;
    private boolean recheck = true;
    private int lastSignal;
    private @Nullable FermentingRecipe recipe;
    private LaneRoutes routes;
    private boolean pkgOpen;
    private ItemStack pkgLike = ItemStack.EMPTY;
    private String pkgAddress = "";

    public FermentationRowBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, ParallelTier tier) {
        super(type, pos, state);
        this.tier = tier;
    }

    private FluidTank tank(int capacity, boolean isInput) {
        return new FluidTank(capacity) {
            @Override
            protected void onContentsChanged() {
                if (isInput)
                    recheck = true;
                markDirty();
            }
        };
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public ParallelTier tier() {
        return tier;
    }

    // ---- Lanes --------------------------------------------------------------------------------------------------

    private boolean isLane() {
        return getBlockState().getBlock() instanceof FluidRowBlock.Lane<?>;
    }

    private @Nullable FermentationRowBlockEntity master() {
        if (!isLane())
            return this;
        return level != null && level.getBlockEntity(FluidRowBlock.Lane.masterPos(getBlockState(), worldPosition))
            instanceof FermentationRowBlockEntity m ? m : null;
    }

    private int laneIndex() {
        return isLane() ? FluidRowBlock.Lane.laneIndex(getBlockState()) : LaneBasins.MIDDLE;
    }

    /** The block entity that owns the row's tanks (the master). */
    private FermentationRowBlockEntity holder() {
        FermentationRowBlockEntity master = master();
        return master == null ? this : master;
    }

    public FluidTank[] inputs() {
        return holder().ownInputs;
    }

    public FluidTank fluidOut() {
        return holder().ownFluidOut;
    }

    public FluidTank gasOut() {
        return holder().ownGasOut;
    }

    public IFluidHandler fluidHandler() {
        return fluidHandler;
    }

    public IItemHandler itemHandler() {
        return itemHandler;
    }

    public FermentationVatBlockEntity.State state() {
        return stalled ? FermentationVatBlockEntity.State.STALLED
            : running ? FermentationVatBlockEntity.State.RUNNING : FermentationVatBlockEntity.State.IDLE;
    }

    public int progressPercent() {
        return recipe == null || recipeTime <= 0 ? 0 : Math.min(100, (int) (progress * 100 / recipeTime));
    }

    @Override
    public int comparator() {
        int amount = fluidOut().getFluidAmount();
        return amount <= 0 ? 0 : Math.max(1, amount * 15 / FLUID_OUT_CAPACITY);
    }

    private void markDirty() {
        dirty = true;
        setChanged();
    }

    // ---- Recipes ------------------------------------------------------------------------------------------------

    private List<RecipeHolder<FermentingRecipe>> recipes() {
        return level.getRecipeManager().getAllRecipesFor(FermentationVats.FERMENTING.<SingleRecipeInput, FermentingRecipe>getType());
    }

    private boolean isRecipeFluid(FluidStack fluid) {
        if (level == null || fluid.isEmpty())
            return false;
        for (RecipeHolder<FermentingRecipe> holder : recipes())
            for (var ingredient : holder.value().fluidInputs())
                if (ingredient.ingredient().test(fluid))
                    return true;
        return false;
    }

    public boolean acceptsItem(ItemStack stack) {
        if (level == null || stack.isEmpty())
            return false;
        for (RecipeHolder<FermentingRecipe> holder : recipes())
            if (holder.value().acceptsItem(stack))
                return true;
        return false;
    }

    private void findRecipe() {
        recheck = false;
        FluidTank[] inputs = inputs();
        if (recipe != null && recipe.canRun(inputInv, inputs))
            return;
        FermentingRecipe found = null;
        for (RecipeHolder<FermentingRecipe> holder : recipes())
            if (holder.value().canRun(inputInv, inputs)) {
                found = holder.value();
                break;
            }
        setRecipe(found);
    }

    private void setRecipe(@Nullable FermentingRecipe next) {
        if (next == recipe)
            return;
        boolean restore = recipe == null && next != null && (running || stalled);
        recipe = next;
        if (!restore) {
            progress = 0;
            stalled = false;
            running = false;
        }
        recipeTime = next == null ? 0 : next.time();
        markDirty();
    }

    // ---- Processing ---------------------------------------------------------------------------------------------

    @Override
    public void tick() {
        super.tick();
        if (level == null)
            return;
        if (level.isClientSide) {
            if (running && level.getGameTime() % 4 == 0)
                level.addParticle(ParticleTypes.BUBBLE_POP, worldPosition.getX() + 0.3 + level.random.nextDouble() * 0.4,
                    worldPosition.getY() + 1.05, worldPosition.getZ() + 0.3 + level.random.nextDouble() * 0.4, 0, 0.02, 0);
            return;
        }
        if (dirty && level.getGameTime() % 5 == 0) {
            dirty = false;
            sendData();
            int signal = comparator();
            if (signal != lastSignal) {
                lastSignal = signal;
                level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
            }
        }
        if (recheck)
            findRecipe();
        if (recipe == null) {
            setFlags(false, false);
            repackIfDone();
            return;
        }
        if (progress < recipeTime)
            progress++;
        if (progress < recipeTime) {
            setFlags(true, false);
            return;
        }
        if (complete(recipe)) {
            progress = 0;
            recheck = true;
            setFlags(true, false);
        } else
            setFlags(false, true);
    }

    private void setFlags(boolean running, boolean stalled) {
        if (this.running == running && this.stalled == stalled)
            return;
        this.running = running;
        this.stalled = stalled;
        markDirty();
    }

    private boolean complete(FermentingRecipe recipe) {
        FluidTank[] inputs = inputs();
        if (!recipe.canRun(inputInv, inputs)) {
            recheck = true;
            return false;
        }
        List<ItemStack> items = new ArrayList<>(recipe.rollResults(level.random));
        FluidTank fluidTest = copy(fluidOut());
        FluidTank gasTest = copy(gasOut());
        for (FluidStack result : recipe.getFluidResults()) {
            FluidTank target = isGas(result) ? gasTest : fluidTest;
            if (target.fill(result, IFluidHandler.FluidAction.EXECUTE) < result.getAmount())
                return false;
        }
        if (!ProcessingOutputs.itemsFit(outputInv, items))
            return false;
        recipe.consume(inputInv, inputs);
        for (FluidStack result : recipe.getFluidResults())
            (isGas(result) ? gasOut() : fluidOut()).fill(result, IFluidHandler.FluidAction.EXECUTE);
        for (ItemStack stack : items)
            ItemHandlerHelper.insertItemStacked(outputInv, stack, false);
        markDirty();
        return true;
    }

    private static boolean isGas(FluidStack stack) {
        return stack.getFluidType().isLighterThanAir();
    }

    private static FluidTank copy(FluidTank tank) {
        FluidTank copy = new FluidTank(tank.getCapacity());
        copy.setFluid(tank.getFluid().copy());
        return copy;
    }

    // ---- Packages (Routed) --------------------------------------------------------------------------------------

    private boolean acceptsPackage(ItemStack stack) {
        FermentationRowBlockEntity master = master();
        if (!tier.routed() || level == null || master == null || pkgOpen || !PackageItem.isPackage(stack)
            || !master.route(laneIndex()).accepts(stack) || PackageProcessing.isDone(stack, master.worldPosition))
            return false;
        List<ItemStack> contents = PackageProcessing.contents(stack);
        if (contents.isEmpty())
            return false;
        ItemStackHandler test = new ItemStackHandler(inputInv.getSlots());
        for (int slot = 0; slot < test.getSlots(); slot++)
            test.setStackInSlot(slot, inputInv.getStackInSlot(slot).copy());
        for (ItemStack content : contents) {
            if (PackageItem.isPackage(content) || !acceptsItem(content))
                return false;
            if (!ItemHandlerHelper.insertItemStacked(test, content, false).isEmpty())
                return false;
        }
        return true;
    }

    private void openPackage(ItemStack stack) {
        for (ItemStack content : PackageProcessing.contents(stack))
            ItemHandlerHelper.insertItemStacked(inputInv, content, false);
        pkgOpen = true;
        pkgLike = stack.copyWithCount(1);
        pkgAddress = PackageItem.getAddress(stack);
        markDirty();
    }

    /** Whether some recipe could still use the items in the input slots (its fluids may be missing). */
    private boolean itemsStillUsable() {
        for (RecipeHolder<FermentingRecipe> holder : recipes())
            if (holder.value().matchesItems(inputInv))
                return true;
        return false;
    }

    /** A Routed lane that opened a package and has nothing left to ferment repacks what it holds. */
    private void repackIfDone() {
        if (!pkgOpen || level.getGameTime() % 10 != 0 || itemsStillUsable())
            return;
        FermentationRowBlockEntity master = master();
        if (master == null)
            return;
        List<ItemStack> stacks = new ArrayList<>();
        for (ItemStackHandler inv : new ItemStackHandler[] {outputInv, inputInv})
            for (int slot = 0; slot < inv.getSlots(); slot++)
                if (!inv.getStackInSlot(slot).isEmpty())
                    stacks.add(inv.getStackInSlot(slot).copy());
        if (!stacks.isEmpty()) {
            List<ItemStack> packages = PackageProcessing.pack(stacks, pkgLike,
                master.route(laneIndex()).outputFor(pkgAddress), master.worldPosition);
            ItemStackHandler test = new ItemStackHandler(outputInv.getSlots());
            if (!ProcessingOutputs.itemsFit(test, packages))
                return;
            for (int slot = 0; slot < outputInv.getSlots(); slot++)
                outputInv.setStackInSlot(slot, ItemStack.EMPTY);
            for (int slot = 0; slot < inputInv.getSlots(); slot++)
                inputInv.setStackInSlot(slot, ItemStack.EMPTY);
            for (ItemStack box : packages)
                ItemHandlerHelper.insertItemStacked(outputInv, box, false);
        }
        pkgOpen = false;
        pkgLike = ItemStack.EMPTY;
        pkgAddress = "";
        markDirty();
    }

    // ---- Interaction --------------------------------------------------------------------------------------------

    @Override
    public ItemInteractionResult useItem(ItemStack stack, Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.isEmpty())
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (FluidUtil.interactWithFluidHandler(player, hand, level, worldPosition, hit.getDirection()))
            return ItemInteractionResult.SUCCESS;
        ItemStack rest;
        if (PackageItem.isPackage(stack))
            rest = itemHandler.insertItem(0, stack.copy(), false);
        else if (acceptsItem(stack))
            rest = ItemHandlerHelper.insertItemStacked(inputInv, stack.copy(), false);
        else
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (rest.getCount() == stack.getCount())
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!player.isCreative())
            player.setItemInHand(hand, rest);
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    public InteractionResult useEmpty(Player player) {
        if (!takeAll(outputInv, player))
            takeAll(inputInv, player);
        return InteractionResult.SUCCESS;
    }

    private static boolean takeAll(ItemStackHandler inv, Player player) {
        boolean any = false;
        for (int slot = 0; slot < inv.getSlots(); slot++) {
            ItemStack inSlot = inv.getStackInSlot(slot);
            if (inSlot.isEmpty())
                continue;
            any = true;
            player.getInventory().placeItemBackInInventory(inSlot.copy());
            inv.setStackInSlot(slot, ItemStack.EMPTY);
        }
        return any;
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
        FermentationRowBlockEntity master = master();
        return master == null ? LaneRoute.EMPTY : master.routes().get(index);
    }

    @Override
    public void setRoute(int index, LaneRoute route) {
        FermentationRowBlockEntity master = master();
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
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.putFloat("Progress", progress);
        compound.putInt("RecipeTime", recipeTime);
        compound.putBoolean("Stalled", stalled);
        compound.putBoolean("Running", running);
        compound.put("InputItems", inputInv.serializeNBT(registries));
        compound.put("OutputItems", outputInv.serializeNBT(registries));
        compound.putBoolean("PackageOpen", pkgOpen);
        compound.put("PackageLike", pkgLike.saveOptional(registries));
        compound.putString("PackageAddress", pkgAddress);
        if (!isLane()) {
            compound.put("InputA", ownInputs[0].writeToNBT(registries, new CompoundTag()));
            compound.put("InputB", ownInputs[1].writeToNBT(registries, new CompoundTag()));
            compound.put("FluidOut", ownFluidOut.writeToNBT(registries, new CompoundTag()));
            compound.put("GasOut", ownGasOut.writeToNBT(registries, new CompoundTag()));
            routes().write(compound);
        }
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        progress = compound.getFloat("Progress");
        recipeTime = compound.getInt("RecipeTime");
        stalled = compound.getBoolean("Stalled");
        running = compound.getBoolean("Running");
        readInv(inputInv, compound.getCompound("InputItems"), registries);
        readInv(outputInv, compound.getCompound("OutputItems"), registries);
        pkgOpen = compound.getBoolean("PackageOpen");
        pkgLike = ItemStack.parseOptional(registries, compound.getCompound("PackageLike"));
        pkgAddress = compound.getString("PackageAddress");
        if (compound.contains("InputA")) {
            ownInputs[0].readFromNBT(registries, compound.getCompound("InputA"));
            ownInputs[1].readFromNBT(registries, compound.getCompound("InputB"));
            ownFluidOut.readFromNBT(registries, compound.getCompound("FluidOut"));
            ownGasOut.readFromNBT(registries, compound.getCompound("GasOut"));
            routes().read(compound);
        }
        recheck = true;
        super.read(compound, registries, clientPacket);
    }

    private static void readInv(ItemStackHandler inv, CompoundTag tag, HolderLookup.Provider registries) {
        ItemStackHandler saved = new ItemStackHandler();
        saved.deserializeNBT(registries, tag);
        for (int slot = 0; slot < inv.getSlots(); slot++)
            inv.setStackInSlot(slot, slot < saved.getSlots() ? saved.getStackInSlot(slot) : ItemStack.EMPTY);
    }

    // ---- Goggles ------------------------------------------------------------------------------------------------

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        FermentationVatBlockEntity.State st = state();
        ChatFormatting colour = switch (st) {
            case RUNNING -> ChatFormatting.GOLD;
            case STALLED -> ChatFormatting.RED;
            case IDLE -> ChatFormatting.GREEN;
        };
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.fermentation_vat.state",
            Component.translatable("createevenmorerecipes.fermentation_vat.state." + st.name().toLowerCase())
                .withStyle(colour))).withStyle(ChatFormatting.GRAY));
        if (st == FermentationVatBlockEntity.State.RUNNING)
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.fermentation_vat.progress",
                progressPercent())).withStyle(ChatFormatting.GREEN));
        if (stalled)
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.fermentation_vat.stalled"))
                .withStyle(ChatFormatting.RED));
        containedFluidTooltip(tooltip, isPlayerSneaking, fluidHandler);
        return true;
    }

    // ---- Capabilities -------------------------------------------------------------------------------------------

    /** Four shared tanks: [0] and [1] inputs (fill), [2] fluid output and [3] gas output (drain). */
    private class VatFluids implements IFluidHandler {

        private FluidTank tank(int index) {
            return switch (index) {
                case 0 -> inputs()[0];
                case 1 -> inputs()[1];
                case 2 -> fluidOut();
                default -> gasOut();
            };
        }

        @Override
        public int getTanks() {
            return 4;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return tank(tank).getFluid();
        }

        @Override
        public int getTankCapacity(int tank) {
            return tank(tank).getCapacity();
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return tank < 2 && isRecipeFluid(stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            if (!isRecipeFluid(resource))
                return 0;
            for (FluidTank tank : inputs())
                if (!tank.isEmpty() && FluidStack.isSameFluidSameComponents(tank.getFluid(), resource))
                    return tank.fill(resource, action);
            for (FluidTank tank : inputs())
                if (tank.isEmpty())
                    return tank.fill(resource, action);
            return 0;
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            if (resource.isEmpty())
                return FluidStack.EMPTY;
            for (FluidTank tank : new FluidTank[] {fluidOut(), gasOut()}) {
                FluidStack drained = tank.drain(resource, action);
                if (!drained.isEmpty())
                    return drained;
            }
            return FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            for (FluidTank tank : new FluidTank[] {fluidOut(), gasOut()}) {
                FluidStack drained = tank.drain(maxDrain, action);
                if (!drained.isEmpty())
                    return drained;
            }
            return FluidStack.EMPTY;
        }
    }

    /** Slots 0-3 take recipe items and (Routed) packages, slots 4-12 give the products. */
    private class VatItems implements IItemHandler {

        @Override
        public int getSlots() {
            return FermentationVatBlockEntity.INPUT_SLOTS + FermentationVatBlockEntity.OUTPUT_SLOTS;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return slot < FermentationVatBlockEntity.INPUT_SLOTS ? inputInv.getStackInSlot(slot)
                : outputInv.getStackInSlot(slot - FermentationVatBlockEntity.INPUT_SLOTS);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (slot >= FermentationVatBlockEntity.INPUT_SLOTS)
                return stack;
            if (PackageItem.isPackage(stack)) {
                if (!acceptsPackage(stack))
                    return stack;
                if (!simulate)
                    openPackage(stack);
                return stack.copyWithCount(stack.getCount() - 1);
            }
            if (!acceptsItem(stack))
                return stack;
            return inputInv.insertItem(slot, stack, simulate);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return slot < FermentationVatBlockEntity.INPUT_SLOTS ? ItemStack.EMPTY
                : outputInv.extractItem(slot - FermentationVatBlockEntity.INPUT_SLOTS, amount, simulate);
        }

        @Override
        public int getSlotLimit(int slot) {
            return slot < FermentationVatBlockEntity.INPUT_SLOTS ? inputInv.getSlotLimit(slot)
                : outputInv.getSlotLimit(slot - FermentationVatBlockEntity.INPUT_SLOTS);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot < FermentationVatBlockEntity.INPUT_SLOTS && (PackageItem.isPackage(stack) ? acceptsPackage(stack)
                : acceptsItem(stack));
        }
    }
}
