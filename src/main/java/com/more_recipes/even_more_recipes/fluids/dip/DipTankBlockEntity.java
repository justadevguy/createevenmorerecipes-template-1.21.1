package com.more_recipes.even_more_recipes.fluids.dip;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.compressed_kinetics.CompressionTier;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.kinetics.belt.behaviour.DirectBeltInputBehaviour;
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
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The Dip Tank (Fluid Expansion B7): a non-kinetic 4000 mB bath that dips ONE item at a time in its fluid (recipe type
 * {@code createevenmorerecipes:dipping}: one item and one fluid in, one item out, the fluid amount per item).
 * <p>
 * Items enter the input slot through the top and the three back and side faces; the result leaves through the
 * {@code facing} face (and the bottom): the tank pushes it into whatever item handler is there (belt, hopper, chest),
 * drops it if that space is empty, and otherwise keeps it in the output slot. A recipe starts only if the tank holds
 * the fluid for it and runs {@code processing_time} ticks; the fluid is used and the result inserted at the end, and
 * only if the output slot has room (otherwise it waits at full progress and uses nothing).
 * <p>
 * The {@code compressed} flag is for the F10 tier: {@value CompressedMachine#SPEED_MULTIPLIER}x faster, 8x tank.
 */
public class DipTankBlockEntity extends SmartBlockEntity implements CompressedMachine, IHaveGoggleInformation {

    public static final int CAPACITY = 4000;
    public static final int COMPRESSED_FACTOR = 8;
    public static final int INPUT_SLOT = 0;
    public static final int OUTPUT_SLOT = 1;

    /** What the tank is doing (goggles). Synced to the client. */
    public enum State { IDLE, DIPPING, STALLED, MISSING_FLUID }

    private final boolean compressed;
    private final CompressionTier compressionTier;
    public final FluidTank tank;
    public final ItemStackHandler inputInv;
    public final ItemStackHandler outputInv;
    private final IFluidHandler fluidHandler = new DipFluids();
    private final IItemHandler allItems = new DipItems(true, true);
    private final IItemHandler inOnly = new DipItems(true, false);
    private final IItemHandler outOnly = new DipItems(false, true);
    /** Client: smoothed fill of the bath. */
    public final LerpedFloat fluidLevel = LerpedFloat.linear().startWithValue(0);

    private boolean levelInit;
    private ItemStack dipping = ItemStack.EMPTY;
    private float progress;
    private int time = DippingRecipe.DEFAULT_TIME;
    private State state = State.IDLE;
    private boolean dirty;

    public DipTankBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState, boolean compressed) {
        super(type, pos, blockState);
        this.compressed = compressed;
        this.compressionTier = WorkshopMachines.tierOf(compressed, blockState);
        setLazyTickRate(10);
        tank = new FluidTank(CAPACITY * (compressed ? COMPRESSED_FACTOR : 1)
            * (compressionTier == CompressionTier.SUPER ? CompressionTier.SUPER_TANK_FACTOR : 1), this::isRecipeFluid) {
            @Override
            protected void onContentsChanged() {
                markDirty();
            }
        };
        inputInv = new ItemStackHandler(1) {
            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return isRecipeItem(stack);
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

    @Override
    public boolean isCompressed() {
        return compressed;
    }

    @Override
    public CompressionTier compressionTier() {
        return compressionTier;
    }

    // ---- Recipes ------------------------------------------------------------------------------------------------

    private static @Nullable RecipeManager cachedManager;
    private static List<RecipeHolder<DippingRecipe>> cachedRecipes = List.of();

    private List<RecipeHolder<DippingRecipe>> recipes() {
        RecipeManager manager = level.getRecipeManager();
        if (manager != cachedManager) {
            cachedRecipes = manager.getAllRecipesFor(Dips.DIPPING.<SingleRecipeInput, DippingRecipe>getType());
            cachedManager = manager;
        }
        return cachedRecipes;
    }

    private boolean isRecipeItem(ItemStack stack) {
        if (getLevel() == null || stack.isEmpty())
            return false;
        for (RecipeHolder<DippingRecipe> holder : recipes())
            if (holder.value().matchesItem(stack))
                return true;
        return false;
    }

    private boolean isRecipeFluid(FluidStack stack) {
        if (getLevel() == null || stack.isEmpty())
            return false;
        for (RecipeHolder<DippingRecipe> holder : recipes())
            if (holder.value().fluidInput().ingredient().test(stack))
                return true;
        return false;
    }

    /** The recipe for this item whose fluid the tank holds, else any recipe for the item (to name the missing fluid). */
    private @Nullable DippingRecipe recipeFor(ItemStack stack, boolean needFluid) {
        DippingRecipe any = null;
        for (RecipeHolder<DippingRecipe> holder : recipes()) {
            DippingRecipe recipe = holder.value();
            if (!recipe.matchesItem(stack))
                continue;
            if (recipe.matchesFluid(tank.getFluid()))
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

    /** Output (extract only) at the {@code facing} face and the bottom, input (insert only) elsewhere, both for {@code null}. */
    public IItemHandler itemHandler(@Nullable Direction side) {
        if (side == null)
            return allItems;
        return side == getBlockState().getValue(DipTankBlock.FACING) || side == Direction.DOWN ? outOnly : inOnly;
    }

    public State state() {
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

    public int comparatorSignal() {
        return ItemHandlerHelper.calcRedstoneFromInventory(outputInv);
    }

    // ---- Processing ---------------------------------------------------------------------------------------------

    private void markDirty() {
        dirty = true;
        setChanged();
    }

    private void setState(State value) {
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
            if (state == State.DIPPING && progress < time)
                progress += (int) compressionTier.speedFactor();
            return;
        }
        if (dirty && level.getGameTime() % 5 == 0) {
            dirty = false;
            sendData();
        }
        tickDipping();
        if (level.getGameTime() % 4 == 0)
            eject();
    }

    private void tickDipping() {
        if (dipping.isEmpty()) {
            progress = 0;
            ItemStack input = inputInv.getStackInSlot(0);
            if (input.isEmpty()) {
                setState(State.IDLE);
                return;
            }
            DippingRecipe recipe = recipeFor(input, false);
            if (recipe == null) {
                setState(State.IDLE);
                return;
            }
            if (!recipe.matchesFluid(tank.getFluid())) {
                setState(State.MISSING_FLUID);
                return;
            }
            dipping = inputInv.extractItem(0, 1, false);
            time = recipe.time();
            markDirty();
        }

        DippingRecipe recipe = recipeFor(dipping, false);
        if (recipe == null) {
            // The recipe is gone (a reload): hand the item back.
            if (ItemHandlerHelper.insertItemStacked(outputInv, dipping, true).isEmpty()) {
                ItemHandlerHelper.insertItemStacked(outputInv, dipping, false);
                dipping = ItemStack.EMPTY;
                progress = 0;
                markDirty();
                setState(State.IDLE);
            } else
                setState(State.STALLED);
            return;
        }
        time = recipe.time();
        if (progress < time) {
            progress += (int) compressionTier.speedFactor();
            setState(State.DIPPING);
            if (level.getGameTime() % 10 == 0)
                dirty = true;
            if (progress < time)
                return;
        }
        if (!recipe.matchesFluid(tank.getFluid())) {
            setState(State.MISSING_FLUID);
            return;
        }
        ItemStack result = recipe.result();
        if (!ItemHandlerHelper.insertItemStacked(outputInv, result, true).isEmpty()) {
            setState(State.STALLED);
            return;
        }
        tank.drain(recipe.fluidInput().amount(), IFluidHandler.FluidAction.EXECUTE);
        ItemHandlerHelper.insertItemStacked(outputInv, result, false);
        dipping = ItemStack.EMPTY;
        progress = 0;
        level.playSound(null, worldPosition, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 0.4f,
            1.2f + level.random.nextFloat() * 0.2f);
        markDirty();
        setState(State.IDLE);
    }

    /** Pushes one finished item out of the facing side: into a handler there, or onto the ground if the space is empty. */
    private void eject() {
        ItemStack out = outputInv.getStackInSlot(0);
        if (out.isEmpty())
            return;
        Direction facing = getBlockState().getValue(DipTankBlock.FACING);
        BlockPos target = worldPosition.relative(facing);
        IItemHandler handler = level.getCapability(Capabilities.ItemHandler.BLOCK, target, facing.getOpposite());
        if (handler != null) {
            ItemStack one = out.copyWithCount(1);
            ItemStack rest = ItemHandlerHelper.insertItemStacked(handler, one, false);
            if (rest.isEmpty())
                outputInv.extractItem(0, 1, false);
        } else if (level.getBlockState(target).getCollisionShape(level, target).isEmpty()) {
            Vec3 at = Vec3.atCenterOf(worldPosition).add(facing.getStepX() * 0.6, -0.2, facing.getStepZ() * 0.6);
            ItemEntity entity = new ItemEntity(level, at.x, at.y, at.z, outputInv.extractItem(0, 1, false));
            entity.setDeltaMovement(facing.getStepX() * 0.1, 0.05, facing.getStepZ() * 0.1);
            level.addFreshEntity(entity);
        }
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
        if (!dipping.isEmpty())
            Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5,
                worldPosition.getZ() + 0.5, dipping);
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.putFloat("Progress", progress);
        compound.putInt("Time", time);
        compound.putInt("State", state.ordinal());
        compound.put("Tank", tank.writeToNBT(registries, new CompoundTag()));
        compound.put("Input", inputInv.serializeNBT(registries));
        compound.put("Output", outputInv.serializeNBT(registries));
        compound.put("Dipping", dipping.saveOptional(registries));
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        progress = compound.getFloat("Progress");
        time = Math.max(1, compound.getInt("Time"));
        State[] states = State.values();
        state = states[Math.floorMod(compound.getInt("State"), states.length)];
        tank.readFromNBT(registries, compound.getCompound("Tank"));
        inputInv.deserializeNBT(registries, compound.getCompound("Input"));
        outputInv.deserializeNBT(registries, compound.getCompound("Output"));
        dipping = ItemStack.parseOptional(registries, compound.getCompound("Dipping"));
        super.read(compound, registries, clientPacket);
        if (clientPacket) {
            float target = tank.getFluidAmount() / (float) tank.getCapacity();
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
        compressionTier.addGoggleLine(tooltip);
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

    /** One tank: fill only, and only fluids some recipe takes. */
    private class DipFluids implements IFluidHandler {

        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public FluidStack getFluidInTank(int index) {
            return tank.getFluid();
        }

        @Override
        public int getTankCapacity(int index) {
            return tank.getCapacity();
        }

        @Override
        public boolean isFluidValid(int index, FluidStack stack) {
            return isRecipeFluid(stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            if (!isRecipeFluid(resource))
                return 0;
            if (!tank.isEmpty() && !FluidStack.isSameFluidSameComponents(tank.getFluid(), resource))
                return 0;
            return tank.fill(resource, action);
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            // Only a fluid no recipe takes (left after a reload) can be drained, so the bath never jams.
            return !tank.isEmpty() && !isRecipeFluid(tank.getFluid()) ? tank.drain(resource, action) : FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return !tank.isEmpty() && !isRecipeFluid(tank.getFluid()) ? tank.drain(maxDrain, action) : FluidStack.EMPTY;
        }
    }

    /** Slot 0 takes items the recipes dip, slot 1 is the output (extract only). */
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
            return slot == INPUT_SLOT ? inputInv.getStackInSlot(0) : outputInv.getStackInSlot(0);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return in && slot == INPUT_SLOT ? inputInv.insertItem(0, stack, simulate) : stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (!out || slot != OUTPUT_SLOT)
                return ItemStack.EMPTY;
            return outputInv.extractItem(0, amount, simulate);
        }

        @Override
        public int getSlotLimit(int slot) {
            return slot == INPUT_SLOT ? inputInv.getSlotLimit(0) : outputInv.getSlotLimit(0);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return in && slot == INPUT_SLOT && inputInv.isItemValid(0, stack);
        }
    }
}
