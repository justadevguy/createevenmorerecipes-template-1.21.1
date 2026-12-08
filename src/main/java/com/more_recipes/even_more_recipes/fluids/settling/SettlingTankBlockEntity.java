package com.more_recipes.even_more_recipes.fluids.settling;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import com.more_recipes.even_more_recipes.ore_processing.ProcessingOutputs;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.item.ItemHelper;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The Settling Tank (Fluid Expansion B5): a passive, non-kinetic tank that separates one fluid into up to two fluids
 * and an item (recipe type {@code createevenmorerecipes:settling}).
 * <p>
 * Tanks: an 8000 mB input (fill only, only fluids some recipe takes) and two 4000 mB outputs (drain only). One output
 * item slot holds up to 9 items. A run completes after {@code processing_time} ticks, consuming the input and adding
 * all outputs only if ALL of them fit (otherwise it stalls at full progress and consumes nothing). The recipe's
 * output fluid goes into the output tank already holding it, else an empty one, so a recipe that returns its own
 * input fluid (Crude Oil 1000 -> Crude Oil 900 + Brine 100) just refills a different tank.
 * <p>
 * The {@code compressed} flag is for the F10 tier: {@value CompressedMachine#SPEED_MULTIPLIER}x faster, 8x tanks.
 */
public class SettlingTankBlockEntity extends SmartBlockEntity implements CompressedMachine, IHaveGoggleInformation {

    public static final int INPUT_CAPACITY = 8000;
    public static final int OUTPUT_CAPACITY = 4000;
    public static final int OUTPUT_STACK_LIMIT = 9;
    public static final int COMPRESSED_FACTOR = 8;

    /** What the tank is doing, for goggles. */
    public enum State { IDLE, RUNNING, STALLED }

    private final boolean compressed;
    public final FluidTank input;
    public final FluidTank outputA;
    public final FluidTank outputB;
    public final ItemStackHandler outputInv;
    private final IFluidHandler fluidHandler = new SettlingFluidHandler();
    private final IItemHandler itemHandler = new SettlingItems();

    private float progress;
    private int recipeTime;
    private boolean active;
    private boolean stalled;
    private boolean dirty;
    private boolean recheck = true;
    private @Nullable SettlingRecipe lastRecipe;

    public SettlingTankBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state);
        this.compressed = compressed;
        int factor = compressed ? COMPRESSED_FACTOR : 1;
        input = tank(INPUT_CAPACITY * factor, true);
        outputA = tank(OUTPUT_CAPACITY * factor, false);
        outputB = tank(OUTPUT_CAPACITY * factor, false);
        outputInv = new ItemStackHandler(1) {
            @Override
            public int getSlotLimit(int slot) {
                return OUTPUT_STACK_LIMIT;
            }

            @Override
            protected void onContentsChanged(int slot) {
                markDirty();
            }
        };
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

    @Override
    public boolean isCompressed() {
        return compressed;
    }

    public IFluidHandler fluidHandler() {
        return fluidHandler;
    }

    public IItemHandler itemHandler() {
        return itemHandler;
    }

    public State state() {
        if (stalled)
            return State.STALLED;
        return active ? State.RUNNING : State.IDLE;
    }

    /** Progress of the current run, 0 to 100. */
    public int progressPercent() {
        return !active || recipeTime <= 0 ? 0 : Math.min(100, (int) (progress * 100 / recipeTime));
    }

    private void markDirty() {
        dirty = true;
        setChanged();
    }

    // ---- Processing ---------------------------------------------------------------------------------------------

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        if (dirty && level.getGameTime() % 5 == 0) {
            dirty = false;
            sendData();
        }
        SettlingRecipe recipe = findRecipe();
        if (recipe == null) {
            setStalled(false);
            return;
        }
        if (input.getFluidAmount() < recipe.fluidInput().amount()) {
            // Not enough yet: wait without progress.
            progress = 0;
            setStalled(false);
            return;
        }
        int time = recipe.time();
        if (progress < time)
            progress = Math.min(time, progress + (compressed ? SPEED_MULTIPLIER : 1));
        if (progress < time)
            return;
        if (complete(recipe)) {
            progress = 0;
            setStalled(false);
        } else
            setStalled(true);
    }

    private void setStalled(boolean value) {
        if (stalled == value)
            return;
        stalled = value;
        markDirty();
    }

    private void setRecipe(@Nullable SettlingRecipe recipe) {
        if (recipe == lastRecipe)
            return;
        lastRecipe = recipe;
        progress = 0;
        recipeTime = recipe == null ? 0 : recipe.time();
        active = recipe != null;
        markDirty();
    }

    /** The recipe the input tank satisfies; searches again only after the input changed. */
    private @Nullable SettlingRecipe findRecipe() {
        FluidStack fluid = input.getFluid();
        if (fluid.isEmpty()) {
            setRecipe(null);
            return null;
        }
        if (lastRecipe != null && lastRecipe.matchesFluid(fluid))
            return lastRecipe;
        if (lastRecipe == null && !recheck)
            return null;
        recheck = false;
        SettlingRecipe found = null;
        for (RecipeHolder<SettlingRecipe> holder : recipes()) {
            if (holder.value().matchesFluid(fluid)) {
                found = holder.value();
                break;
            }
        }
        setRecipe(found);
        return found;
    }

    private static @Nullable RecipeManager cachedManager;
    private static List<RecipeHolder<SettlingRecipe>> cachedRecipes = List.of();

    private List<RecipeHolder<SettlingRecipe>> recipes() {
        RecipeManager manager = level.getRecipeManager();
        if (manager != cachedManager) {
            cachedRecipes = manager.getAllRecipesFor(Settling.SETTLING.<SingleRecipeInput, SettlingRecipe>getType());
            cachedManager = manager;
        }
        return cachedRecipes;
    }

    /** True if some recipe takes this fluid (of any amount). */
    private boolean isRecipeFluid(FluidStack fluid) {
        if (level == null || fluid.isEmpty())
            return false;
        for (RecipeHolder<SettlingRecipe> holder : recipes())
            if (holder.value().fluidInput().ingredient().test(fluid))
                return true;
        return false;
    }

    /** Runs the recipe once if the input holds enough and every output fits. */
    private boolean complete(SettlingRecipe recipe) {
        if (input.getFluidAmount() < recipe.fluidInput().amount() || !recipe.matchesFluid(input.getFluid()))
            return false;
        List<ItemStack> items = new ArrayList<>(recipe.rollResults(level.random));
        // The input is drained first in the simulation: a recipe returning its input fluid still needs its own tank.
        FluidStack[] fluids = ProcessingOutputs.routeFluids(outputA, outputB, recipe.getFluidResults());
        if (fluids == null || !ProcessingOutputs.itemsFit(outputInv, items))
            return false;
        input.drain(recipe.fluidInput().amount(), IFluidHandler.FluidAction.EXECUTE);
        outputA.setFluid(fluids[0]);
        outputB.setFluid(fluids[1]);
        for (ItemStack stack : items)
            ItemHandlerHelper.insertItemStacked(outputInv, stack, false);
        markDirty();
        return true;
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
        ItemHelper.dropContents(level, worldPosition, outputInv);
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.putFloat("Progress", progress);
        compound.putInt("RecipeTime", recipeTime);
        compound.putBoolean("Active", active);
        compound.putBoolean("Stalled", stalled);
        compound.put("Input", input.writeToNBT(registries, new CompoundTag()));
        compound.put("OutputA", outputA.writeToNBT(registries, new CompoundTag()));
        compound.put("OutputB", outputB.writeToNBT(registries, new CompoundTag()));
        compound.put("Items", outputInv.serializeNBT(registries));
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        progress = compound.getFloat("Progress");
        recipeTime = compound.getInt("RecipeTime");
        active = compound.getBoolean("Active");
        stalled = compound.getBoolean("Stalled");
        input.readFromNBT(registries, compound.getCompound("Input"));
        outputA.readFromNBT(registries, compound.getCompound("OutputA"));
        outputB.readFromNBT(registries, compound.getCompound("OutputB"));
        outputInv.deserializeNBT(registries, compound.getCompound("Items"));
        recheck = true;
        super.read(compound, registries, clientPacket);
    }

    // ---- Goggles ------------------------------------------------------------------------------------------------

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        tooltip.add(line(Component.translatable("createevenmorerecipes.settling_tank.state",
            Component.translatable("createevenmorerecipes.settling_tank.state." + state().name().toLowerCase())
                .withStyle(stateColour())), ChatFormatting.GRAY));
        if (state() == State.RUNNING)
            tooltip.add(line(Component.translatable("createevenmorerecipes.settling_tank.progress", progressPercent()),
                ChatFormatting.GREEN));
        containedFluidTooltip(tooltip, isPlayerSneaking, fluidHandler);
        if (stalled)
            tooltip.add(line(Component.translatable("createevenmorerecipes.settling_tank.stalled"), ChatFormatting.RED));
        return true;
    }

    private ChatFormatting stateColour() {
        return switch (state()) {
            case RUNNING -> ChatFormatting.GOLD;
            case STALLED -> ChatFormatting.RED;
            case IDLE -> ChatFormatting.GREEN;
        };
    }

    private static Component line(Component text, ChatFormatting colour) {
        return Component.literal("    ").append(text).withStyle(colour);
    }

    // ---- Capabilities -------------------------------------------------------------------------------------------

    /** Three tanks: [0] input (fill only), [1] and [2] outputs (drain only). */
    private class SettlingFluidHandler implements IFluidHandler {

        private boolean accepts(FluidStack stack) {
            if (stack.isEmpty())
                return false;
            if (!input.isEmpty())
                return FluidStack.isSameFluidSameComponents(input.getFluid(), stack);
            return isRecipeFluid(stack);
        }

        /** Input no recipe takes (after a reload) can be drained so it never jams. */
        private boolean inputStuck() {
            return !input.isEmpty() && !isRecipeFluid(input.getFluid());
        }

        @Override
        public int getTanks() {
            return 3;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return tank == 0 ? input.getFluid() : tank == 1 ? outputA.getFluid() : outputB.getFluid();
        }

        @Override
        public int getTankCapacity(int tank) {
            return tank == 0 ? input.getCapacity() : outputA.getCapacity();
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return tank == 0 && accepts(stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return accepts(resource) ? input.fill(resource, action) : 0;
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            if (resource.isEmpty())
                return FluidStack.EMPTY;
            for (FluidTank tank : new FluidTank[] {outputA, outputB}) {
                FluidStack drained = tank.drain(resource, action);
                if (!drained.isEmpty())
                    return drained;
            }
            return inputStuck() ? input.drain(resource, action) : FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            for (FluidTank tank : new FluidTank[] {outputA, outputB}) {
                FluidStack drained = tank.drain(maxDrain, action);
                if (!drained.isEmpty())
                    return drained;
            }
            return inputStuck() ? input.drain(maxDrain, action) : FluidStack.EMPTY;
        }
    }

    /** The output slot: extract only. */
    private class SettlingItems implements IItemHandler {

        @Override
        public int getSlots() {
            return 1;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return outputInv.getStackInSlot(slot);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return outputInv.extractItem(slot, amount, simulate);
        }

        @Override
        public int getSlotLimit(int slot) {
            return outputInv.getSlotLimit(slot);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return false;
        }
    }
}
