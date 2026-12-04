package com.more_recipes.even_more_recipes.ore_processing.centrifuge;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.bulk_processing.BulkRecipeTypes;
import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.item.ItemHelper;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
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
 * The Centrifuge: spins a fluid apart into fluids and items (recipe type {@code createevenmorerecipes:centrifuging}).
 * <p>
 * It only runs at {@link #MIN_RPM} or more. Progress per tick is RPM / 64 (so a recipe's {@code processing_time} is
 * its length at 64 RPM). When a run completes, its input is consumed and its outputs inserted only if ALL of them fit
 * (items in the output buffer, fluids in the two output tanks); otherwise the machine stalls with full progress until
 * something is taken out. A pipe has to carry the Tailings away, or it stops.
 * <p>
 * Pipes see three tanks: fill goes only into the input tank, drain only comes out of the output tanks (whichever
 * holds something first, so players separate fluids with Smart Fluid Pipes). Item handlers can only extract.
 * <p>
 * The Compressed Centrifuge is the same class with the {@code compressed} flag: {@value CompressedMachine#SPEED_MULTIPLIER}x
 * faster, up to {@value #COMPRESSED_RUNS} runs per cycle, 8x the tank size and twice the output slots.
 */
public class CentrifugeBlockEntity extends KineticBlockEntity implements CompressedMachine {

    public static final int MIN_RPM = 64;
    /** Stress per RPM (like Create's Mechanical Press); the compressed one multiplies it. */
    public static final double STRESS_IMPACT = 8;
    public static final int TANK_CAPACITY = 4000;
    public static final int COMPRESSED_TANK_CAPACITY = 32000;
    public static final int OUTPUT_SLOTS = 9;
    public static final int COMPRESSED_OUTPUT_SLOTS = 18;
    public static final int COMPRESSED_RUNS = 16;

    // These are assigned after super(): Create's constructor runs addBehaviours before this class's fields exist.
    private final boolean compressed;
    public final FluidTank input;
    public final FluidTank outputA;
    public final FluidTank outputB;
    public final ItemStackHandler outputInv;
    private final IFluidHandler fluidHandler = new CentrifugeFluidHandler();
    private final IItemHandler itemHandler;

    private float progress;
    private boolean stalled;
    private boolean dirty;
    private @Nullable CentrifugingRecipe lastRecipe;

    public CentrifugeBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state);
        this.compressed = compressed;
        int capacity = compressed ? COMPRESSED_TANK_CAPACITY : TANK_CAPACITY;
        input = tank(capacity);
        outputA = tank(capacity);
        outputB = tank(capacity);
        outputInv = new ItemStackHandler(compressed ? COMPRESSED_OUTPUT_SLOTS : OUTPUT_SLOTS) {
            @Override
            protected void onContentsChanged(int slot) {
                dirty = true;
                setChanged();
            }
        };
        itemHandler = new OutputOnlyItems();
    }

    private FluidTank tank(int capacity) {
        return new FluidTank(capacity) {
            @Override
            protected void onContentsChanged() {
                dirty = true;
                setChanged();
            }
        };
    }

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

    public boolean isStalled() {
        return stalled;
    }

    /** What the machine is doing, for Display Links. */
    public enum State { IDLE, RUNNING, STALLED, TOO_SLOW }

    public State state() {
        if (stalled)
            return State.STALLED;
        if (lastRecipe == null)
            return State.IDLE;
        return Math.abs(getSpeed()) < MIN_RPM ? State.TOO_SLOW : State.RUNNING;
    }

    /** Progress of the current run, 0 to 100 (server side). */
    public int progressPercent() {
        return lastRecipe == null ? 0 : Math.min(100, (int) (progress * 100 / lastRecipe.time()));
    }

    // ---- Processing -------------------------------------------------------------------------------------------

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        if (dirty && level.getGameTime() % 5 == 0) {
            dirty = false;
            sendData();
        }

        CentrifugingRecipe recipe = findRecipe();
        if (recipe == null) {
            progress = 0;
            setStalled(false);
            return;
        }
        float speed = Math.abs(getSpeed());
        if (speed < MIN_RPM)
            return;

        int time = recipe.time();
        if (progress < time)
            progress = Math.min(time, progress + speed / MIN_RPM * (compressed ? SPEED_MULTIPLIER : 1));
        if (progress < time)
            return;

        if (complete(recipe) > 0) {
            progress = 0;
            setStalled(false);
        } else {
            // Output is full: keep the progress and try again every tick.
            setStalled(true);
        }
    }

    private void setStalled(boolean value) {
        if (stalled == value)
            return;
        stalled = value;
        dirty = true;
        setChanged();
    }

    /** The recipe for the fluid in the input tank, if the tank holds enough of it. */
    private @Nullable CentrifugingRecipe findRecipe() {
        FluidStack fluid = input.getFluid();
        if (fluid.isEmpty()) {
            lastRecipe = null;
            return null;
        }
        if (lastRecipe != null && lastRecipe.matches(fluid))
            return lastRecipe;
        CentrifugingRecipe found = null;
        for (RecipeHolder<CentrifugingRecipe> holder : recipes())
            if (holder.value().matches(fluid)) {
                found = holder.value();
                break;
            }
        if (found != lastRecipe)
            progress = 0;
        lastRecipe = found;
        return found;
    }

    private List<RecipeHolder<CentrifugingRecipe>> recipes() {
        return level.getRecipeManager().getAllRecipesFor(BulkRecipeTypes.CENTRIFUGING.<SingleRecipeInput, CentrifugingRecipe>getType());
    }

    /** True if some recipe takes this fluid (of any amount). */
    private boolean isRecipeFluid(FluidStack fluid) {
        if (level == null)
            return false;
        for (RecipeHolder<CentrifugingRecipe> holder : recipes())
            if (holder.value().input().ingredient().test(fluid))
                return true;
        return false;
    }

    /** Runs the recipe as often as the input and the output room allow (once, or up to 16 times compressed). */
    private int complete(CentrifugingRecipe recipe) {
        int runs = 0;
        int max = compressed ? COMPRESSED_RUNS : 1;
        while (runs < max && recipe.matches(input.getFluid())) {
            List<ItemStack> items = recipe.rollResults(level.random);
            FluidStack[] fluids = routeFluids(recipe.getFluidResults());
            if (fluids == null || !itemsFit(items))
                break;
            input.drain(recipe.input().amount(), IFluidHandler.FluidAction.EXECUTE);
            outputA.setFluid(fluids[0]);
            outputB.setFluid(fluids[1]);
            for (ItemStack stack : items)
                ItemHandlerHelper.insertItemStacked(outputInv, stack, false);
            runs++;
        }
        if (runs > 0) {
            dirty = true;
            setChanged();
        }
        return runs;
    }

    /**
     * Where the fluid results would end up: the new contents of the two output tanks, or null if they don't all fit.
     * A result goes into the tank that already holds that fluid, else into an empty one.
     */
    private @Nullable FluidStack[] routeFluids(List<FluidStack> results) {
        FluidStack[] tanks = {outputA.getFluid().copy(), outputB.getFluid().copy()};
        int capacity = outputA.getCapacity();
        for (FluidStack result : results) {
            int target = -1;
            for (int i = 0; i < 2 && target < 0; i++)
                if (!tanks[i].isEmpty() && FluidStack.isSameFluidSameComponents(tanks[i], result))
                    target = i;
            for (int i = 0; i < 2 && target < 0; i++)
                if (tanks[i].isEmpty())
                    target = i;
            if (target < 0 || tanks[target].getAmount() + result.getAmount() > capacity)
                return null;
            if (tanks[target].isEmpty())
                tanks[target] = result.copy();
            else
                tanks[target].grow(result.getAmount());
        }
        return tanks;
    }

    private boolean itemsFit(List<ItemStack> items) {
        ItemStackHandler test = new ItemStackHandler(outputInv.getSlots());
        for (int slot = 0; slot < outputInv.getSlots(); slot++)
            test.setStackInSlot(slot, outputInv.getStackInSlot(slot).copy());
        for (ItemStack stack : items)
            if (!ItemHandlerHelper.insertItemStacked(test, stack.copy(), false).isEmpty())
                return false;
        return true;
    }

    // ---- Block entity plumbing --------------------------------------------------------------------------------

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
        stalled = compound.getBoolean("Stalled");
        input.readFromNBT(registries, compound.getCompound("Input"));
        outputA.readFromNBT(registries, compound.getCompound("OutputA"));
        outputB.readFromNBT(registries, compound.getCompound("OutputB"));
        outputInv.deserializeNBT(registries, compound.getCompound("Items"));
        super.read(compound, registries, clientPacket);
    }

    // ---- Goggles ----------------------------------------------------------------------------------------------

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        float speed = Math.abs(getSpeed());
        if (speed < MIN_RPM)
            tooltip.add(line(Component.translatable("createevenmorerecipes.centrifuge.too_slow", MIN_RPM), ChatFormatting.RED));
        containedFluidTooltip(tooltip, isPlayerSneaking, fluidHandler);
        if (stalled)
            tooltip.add(line(Component.translatable("createevenmorerecipes.centrifuge.stalled"), ChatFormatting.RED));
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        return true;
    }

    private static Component line(Component text, ChatFormatting colour) {
        return Component.literal("    ").append(text).withStyle(colour);
    }

    // ---- Capabilities -----------------------------------------------------------------------------------------

    /** Three tanks: [0] input, [1] and [2] outputs. */
    private class CentrifugeFluidHandler implements IFluidHandler {

        private boolean accepts(FluidStack stack) {
            if (stack.isEmpty())
                return false;
            if (!input.isEmpty())
                return FluidStack.isSameFluidSameComponents(input.getFluid(), stack);
            return isRecipeFluid(stack);
        }

        /** Input the machine can't use (no recipe takes it, e.g. after a reload) can be drained so it never jams. */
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
            return input.getCapacity();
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

    /** The output buffer, extract only. */
    private class OutputOnlyItems implements IItemHandler {

        @Override
        public int getSlots() {
            return outputInv.getSlots();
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
