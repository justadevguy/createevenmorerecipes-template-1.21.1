package com.more_recipes.even_more_recipes.fluids.pyrolysis;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import com.more_recipes.even_more_recipes.industry.exchanger.HeatDemander;
import com.more_recipes.even_more_recipes.ore_processing.autoclave.AutoclaveHeat;
import com.more_recipes.even_more_recipes.ore_processing.ProcessingOutputs;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.item.ItemHelper;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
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
 * The Pyrolysis Retort (F4a C3): a heated, non-kinetic closed vessel (a sibling of the Steel Crucible) that runs
 * {@code createevenmorerecipes:pyrolysis} recipes: up to 4 items in, no fluid in, items out into a 9 slot buffer, a liquid
 * into the liquid tank and a gas into the gas tank (both 4000 mB, drain only). Heat is read from the block below
 * (Create's heat level through {@link AutoclaveHeat}); a recipe whose heat is missing never progresses and consumes
 * nothing. A finished run is stored only if everything fits, else the Retort stalls with full progress. The
 * {@code compressed} flag (2x speed, up to 16 runs per cycle, 8x tanks, 8 input and 18 output slots) is designed in;
 * F10 registers the Compressed Retort.
 */
public class PyrolysisRetortBlockEntity extends SmartBlockEntity implements CompressedMachine, IHaveGoggleInformation, HeatDemander {

    public static final int TANK_CAPACITY = 4000;
    public static final int COMPRESSED_TANK_CAPACITY = 32000;
    public static final int INPUT_SLOTS = 4;
    public static final int COMPRESSED_INPUT_SLOTS = 8;
    public static final int OUTPUT_SLOTS = 9;
    public static final int COMPRESSED_OUTPUT_SLOTS = 18;
    public static final int COMPRESSED_RUNS = 16;

    private final boolean compressed;
    public final ItemStackHandler inputInv;
    public final FluidTank liquidTank;
    public final FluidTank gasTank;
    public final ItemStackHandler outputInv;
    private final IFluidHandler fluidHandler = new RetortFluids();
    private final IItemHandler itemHandler;

    private float progress;
    private int recipeTime;
    private boolean active;
    private boolean stalled;
    private boolean running;
    private boolean needsHeat;
    private AutoclaveHeat heat = AutoclaveHeat.NONE;
    private boolean dirty;
    private boolean heatScanRequested = true;
    private boolean recheck = true;
    private @Nullable PyrolysisRecipe lastRecipe;

    public PyrolysisRetortBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state);
        this.compressed = compressed;
        setLazyTickRate(10);
        int capacity = compressed ? COMPRESSED_TANK_CAPACITY : TANK_CAPACITY;
        inputInv = new ItemStackHandler(compressed ? COMPRESSED_INPUT_SLOTS : INPUT_SLOTS) {
            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return isRecipeItem(stack);
            }

            @Override
            protected void onContentsChanged(int slot) {
                recheck = true;
                dirty = true;
                setChanged();
            }
        };
        liquidTank = tank(capacity);
        gasTank = tank(capacity);
        outputInv = new ItemStackHandler(compressed ? COMPRESSED_OUTPUT_SLOTS : OUTPUT_SLOTS) {
            @Override
            protected void onContentsChanged(int slot) {
                dirty = true;
                setChanged();
            }
        };
        itemHandler = new RetortItems();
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

    public boolean isStalled() {
        return stalled;
    }

    /** True while the Retort is making progress (server and, through sync, client). */
    public boolean isRunning() {
        return running;
    }

    public AutoclaveHeat heat() {
        return heat;
    }

    public enum State { IDLE, RUNNING, STALLED, NEEDS_HEAT }

    public State state() {
        if (stalled)
            return State.STALLED;
        if (!active)
            return State.IDLE;
        return needsHeat ? State.NEEDS_HEAT : State.RUNNING;
    }

    public int progressPercent() {
        return !active || recipeTime <= 0 ? 0 : Math.min(100, (int) (progress * 100 / recipeTime));
    }

    public void requestHeatScan() {
        heatScanRequested = true;
    }

    @Override
    public HeatCondition heatDemand() {
        return lastRecipe == null || stalled ? HeatCondition.NONE : lastRecipe.heat();
    }

    // ---- Heat -------------------------------------------------------------------------------------------------

    @Override
    public void lazyTick() {
        super.lazyTick();
        if (level == null || level.isClientSide)
            return;
        heatScanRequested = true;
    }

    private void scanHeat() {
        AutoclaveHeat found = AutoclaveHeat.of(level.getBlockState(worldPosition.below()));
        if (found.equals(heat))
            return;
        heat = found;
        recheck = true;
        dirty = true;
        setChanged();
    }

    // ---- Processing -------------------------------------------------------------------------------------------

    @Override
    public void tick() {
        super.tick();
        if (level == null)
            return;
        if (level.isClientSide) {
            clientTick();
            return;
        }
        if (heatScanRequested) {
            heatScanRequested = false;
            scanHeat();
        }
        if (dirty && level.getGameTime() % 5 == 0) {
            dirty = false;
            sendData();
        }

        PyrolysisRecipe recipe = findRecipe();
        if (recipe == null) {
            setNeedsHeat(false);
            setStalled(false);
            setRunning(false);
            return;
        }
        setNeedsHeat(!recipe.heatSatisfied(heat));
        if (needsHeat) {
            setStalled(false);
            setRunning(false);
            return;
        }

        int time = recipe.time();
        if (progress < time)
            progress = Math.min(time, progress + (compressed ? SPEED_MULTIPLIER : 1));
        if (progress < time) {
            setRunning(true);
            return;
        }

        if (complete(recipe) > 0) {
            progress = 0;
            setStalled(false);
            setRunning(true);
        } else {
            setStalled(true);
            setRunning(false);
        }
    }

    private void clientTick() {
        if (!running)
            return;
        var random = level.random;
        if (level.getGameTime() % 5 == 0) {
            double x = worldPosition.getX() + 0.25 + random.nextDouble() * 0.5;
            double z = worldPosition.getZ() + 0.25 + random.nextDouble() * 0.5;
            level.addParticle(ParticleTypes.SMOKE, x, worldPosition.getY() + 1.0, z, 0, 0.03, 0);
        }
    }

    private void setStalled(boolean value) {
        if (stalled == value)
            return;
        stalled = value;
        dirty = true;
        setChanged();
    }

    private void setRunning(boolean value) {
        if (running == value)
            return;
        running = value;
        dirty = true;
        setChanged();
    }

    private void setNeedsHeat(boolean value) {
        if (needsHeat == value)
            return;
        needsHeat = value;
        dirty = true;
        setChanged();
    }

    private boolean inputItemsEmpty() {
        for (int slot = 0; slot < inputInv.getSlots(); slot++)
            if (!inputInv.getStackInSlot(slot).isEmpty())
                return false;
        return true;
    }

    private void setRecipe(@Nullable PyrolysisRecipe recipe) {
        if (recipe == lastRecipe)
            return;
        lastRecipe = recipe;
        progress = 0;
        recipeTime = recipe == null ? 0 : recipe.time();
        active = recipe != null;
        dirty = true;
        setChanged();
    }

    private @Nullable PyrolysisRecipe findRecipe() {
        if (inputItemsEmpty()) {
            setRecipe(null);
            return null;
        }
        if (lastRecipe != null && lastRecipe.matches(inputInv) && (!recheck || lastRecipe.heatSatisfied(heat)))
            return lastRecipe;
        if (lastRecipe == null && !recheck)
            return null;
        recheck = false;
        PyrolysisRecipe found = null;
        for (RecipeHolder<PyrolysisRecipe> holder : recipes()) {
            PyrolysisRecipe candidate = holder.value();
            if (!candidate.matches(inputInv))
                continue;
            if (candidate.heatSatisfied(heat)) {
                found = candidate;
                break;
            }
            if (found == null)
                found = candidate;
        }
        setRecipe(found);
        return found;
    }

    private static @Nullable RecipeManager cachedManager;
    private static List<RecipeHolder<PyrolysisRecipe>> cachedRecipes = List.of();

    private List<RecipeHolder<PyrolysisRecipe>> recipes() {
        RecipeManager manager = level.getRecipeManager();
        if (manager != cachedManager) {
            cachedRecipes = manager.getAllRecipesFor(Pyrolysis.PYROLYSIS.<SingleRecipeInput, PyrolysisRecipe>getType());
            cachedManager = manager;
        }
        return cachedRecipes;
    }

    private boolean isRecipeItem(ItemStack stack) {
        if (level == null || stack.isEmpty())
            return false;
        for (RecipeHolder<PyrolysisRecipe> holder : recipes())
            if (holder.value().usesItem(stack))
                return true;
        return false;
    }

    private static boolean isGas(FluidStack stack) {
        return stack.getFluidType().isLighterThanAir();
    }

    /** True if the fluid results fit: gases into the gas tank, everything else into the liquid tank. */
    private boolean fluidsFit(List<FluidStack> results) {
        int liquid = liquidTank.getFluidAmount();
        int gas = gasTank.getFluidAmount();
        FluidStack liquidKind = liquidTank.getFluid();
        FluidStack gasKind = gasTank.getFluid();
        for (FluidStack result : results) {
            boolean g = isGas(result);
            FluidStack kind = g ? gasKind : liquidKind;
            int amount = g ? gas : liquid;
            if (!kind.isEmpty() && !FluidStack.isSameFluidSameComponents(kind, result))
                return false;
            if (amount + result.getAmount() > (g ? gasTank : liquidTank).getCapacity())
                return false;
            if (g) {
                gas += result.getAmount();
                gasKind = result;
            } else {
                liquid += result.getAmount();
                liquidKind = result;
            }
        }
        return true;
    }

    private int complete(PyrolysisRecipe recipe) {
        int runs = 0;
        int max = compressed ? COMPRESSED_RUNS : 1;
        while (runs < max && recipe.matches(inputInv)) {
            List<ItemStack> items = recipe.rollResults(level.random);
            List<FluidStack> fluids = recipe.getFluidResults();
            if (!fluidsFit(fluids) || !ProcessingOutputs.itemsFit(outputInv, items))
                break;
            recipe.consume(inputInv);
            for (FluidStack result : fluids)
                (isGas(result) ? gasTank : liquidTank).fill(result.copy(), IFluidHandler.FluidAction.EXECUTE);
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

    // ---- Block entity plumbing --------------------------------------------------------------------------------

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
        compound.putBoolean("Active", active);
        compound.putBoolean("Stalled", stalled);
        compound.putBoolean("Running", running);
        compound.putBoolean("NeedsHeat", needsHeat);
        compound.putInt("HeatLevel", heat.level().ordinal());
        compound.putBoolean("HeatUltra", heat.ultra());
        compound.put("Liquid", liquidTank.writeToNBT(registries, new CompoundTag()));
        compound.put("Gas", gasTank.writeToNBT(registries, new CompoundTag()));
        compound.put("InputItems", inputInv.serializeNBT(registries));
        compound.put("Items", outputInv.serializeNBT(registries));
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        progress = compound.getFloat("Progress");
        recipeTime = compound.getInt("RecipeTime");
        active = compound.getBoolean("Active");
        stalled = compound.getBoolean("Stalled");
        running = compound.getBoolean("Running");
        needsHeat = compound.getBoolean("NeedsHeat");
        HeatLevel[] levels = HeatLevel.values();
        heat = new AutoclaveHeat(levels[Math.max(0, Math.min(levels.length - 1, compound.getInt("HeatLevel")))],
            compound.getBoolean("HeatUltra"));
        liquidTank.readFromNBT(registries, compound.getCompound("Liquid"));
        gasTank.readFromNBT(registries, compound.getCompound("Gas"));
        inputInv.deserializeNBT(registries, compound.getCompound("InputItems"));
        outputInv.deserializeNBT(registries, compound.getCompound("Items"));
        recheck = true;
        heatScanRequested = true;
        super.read(compound, registries, clientPacket);
    }

    // ---- Goggles ----------------------------------------------------------------------------------------------

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        tooltip.add(line(Component.translatable("createevenmorerecipes.pyrolysis.state",
            Component.translatable("createevenmorerecipes.pyrolysis.state." + state().name().toLowerCase())
                .withStyle(stateColour())), ChatFormatting.GRAY));
        tooltip.add(line(Component.translatable("createevenmorerecipes.pyrolysis.heat",
            Component.translatable("createevenmorerecipes.crucible.heat." + heat.key())), ChatFormatting.GRAY));
        if (active && needsHeat)
            tooltip.add(line(Component.translatable("createevenmorerecipes.pyrolysis.needs_heat"), ChatFormatting.RED));
        containedFluidTooltip(tooltip, isPlayerSneaking, fluidHandler);
        if (stalled)
            tooltip.add(line(Component.translatable("createevenmorerecipes.pyrolysis.stalled"), ChatFormatting.RED));
        return true;
    }

    private ChatFormatting stateColour() {
        return switch (state()) {
            case RUNNING -> ChatFormatting.GOLD;
            case STALLED, NEEDS_HEAT -> ChatFormatting.RED;
            case IDLE -> ChatFormatting.GREEN;
        };
    }

    private static Component line(Component text, ChatFormatting colour) {
        return Component.literal("    ").append(text).withStyle(colour);
    }

    // ---- Capabilities -----------------------------------------------------------------------------------------

    /** Two tanks, drain only: [0] liquid, [1] gas. */
    private class RetortFluids implements IFluidHandler {

        @Override
        public int getTanks() {
            return 2;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return tank == 0 ? liquidTank.getFluid() : gasTank.getFluid();
        }

        @Override
        public int getTankCapacity(int tank) {
            return liquidTank.getCapacity();
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return false;
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return 0;
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            if (resource.isEmpty())
                return FluidStack.EMPTY;
            for (FluidTank tank : new FluidTank[] {liquidTank, gasTank}) {
                FluidStack drained = tank.drain(resource, action);
                if (!drained.isEmpty())
                    return drained;
            }
            return FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            for (FluidTank tank : new FluidTank[] {liquidTank, gasTank}) {
                FluidStack drained = tank.drain(maxDrain, action);
                if (!drained.isEmpty())
                    return drained;
            }
            return FluidStack.EMPTY;
        }
    }

    /** Slots [0, n) are the input slots (insert only items some recipe uses), the rest the output buffer (extract only). */
    private class RetortItems implements IItemHandler {

        private int inputs() {
            return inputInv.getSlots();
        }

        @Override
        public int getSlots() {
            return inputs() + outputInv.getSlots();
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return slot < inputs() ? inputInv.getStackInSlot(slot) : outputInv.getStackInSlot(slot - inputs());
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return slot < inputs() ? inputInv.insertItem(slot, stack, simulate) : stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (slot >= inputs())
                return outputInv.extractItem(slot - inputs(), amount, simulate);
            return isRecipeItem(inputInv.getStackInSlot(slot)) ? ItemStack.EMPTY : inputInv.extractItem(slot, amount, simulate);
        }

        @Override
        public int getSlotLimit(int slot) {
            return slot < inputs() ? inputInv.getSlotLimit(slot) : outputInv.getSlotLimit(slot - inputs());
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot < inputs() && inputInv.isItemValid(slot, stack);
        }
    }
}
