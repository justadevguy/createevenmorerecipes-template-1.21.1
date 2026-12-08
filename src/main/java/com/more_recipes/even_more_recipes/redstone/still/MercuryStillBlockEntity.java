package com.more_recipes.even_more_recipes.redstone.still;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.industry.exchanger.HeatDemander;
import com.more_recipes.even_more_recipes.redstone.RedstoneSynthesis;
import com.more_recipes.even_more_recipes.redstone.recipe.QuicksilverRefiningRecipe;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * The Mercury Still: a heated, non-kinetic still that refines one fluid into another (recipe type
 * {@code createevenmorerecipes:quicksilver_refining}), like the Pot Still.
 * <p>
 * <b>Heat.</b> The block below is read on lazy ticks and neighbour changes ({@link BlazeBurnerBlock#getHeatLevelOf}).
 * A recipe whose heat is missing never progresses and never consumes anything. Superheated (Seething) runs
 * {@value #SUPERHEATED_FACTOR} times as fast.
 * <p>
 * <b>Progress</b> is {@code speed} per tick (1 here, a constructor argument so tiers can change it), so
 * {@code processing_time} is in ticks. <b>Stall rule:</b> when a cycle completes, its input is consumed and its output
 * inserted only if the output fits whole; otherwise the Still waits with full progress.
 * <p>
 * Pipes see two tanks: fill goes only into the input tank (only fluids some recipe takes), drain only out of the output
 * tank (and a stuck input), from every side. Client sync happens only when a flag, a tank or the progress percent changes.
 */
public class MercuryStillBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, HeatDemander {

    public static final int TANK_CAPACITY = 2000;
    public static final float SPEED = 1f;
    public static final float SUPERHEATED_FACTOR = 1.5f;

    /** What the Still is doing, for goggles. */
    public enum State { IDLE, RUNNING, STALLED, NEEDS_HEAT }

    private final float speed;
    /** Runs per cycle: a cycle takes {@code batch} times the recipe's input and gives {@code batch} times its output. */
    private final int batch;
    public final FluidTank input;
    public final FluidTank output;
    private final IFluidHandler fluidHandler = new StillFluidHandler();

    private float progress;
    private int recipeTime;
    private boolean active;
    private boolean stalled;
    private boolean running;
    private boolean needsHeat;
    private int shownPercent;
    private HeatLevel heat = HeatLevel.NONE;
    private boolean dirty;
    private boolean heatScanRequested = true;
    private boolean recheck = true;
    private @Nullable QuicksilverRefiningRecipe lastRecipe;

    public MercuryStillBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, float speed, int tankCapacity) {
        this(type, pos, state, speed, tankCapacity, 1);
    }

    public MercuryStillBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, float speed, int tankCapacity,
                                   int batch) {
        super(type, pos, state);
        this.speed = speed;
        this.batch = batch;
        setLazyTickRate(10);
        input = new FluidTank(tankCapacity) {
            @Override
            protected void onContentsChanged() {
                recheck = true;
                markDirty();
            }
        };
        output = new FluidTank(tankCapacity) {
            @Override
            protected void onContentsChanged() {
                markDirty();
                if (level != null)
                    level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
            }
        };
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public IFluidHandler fluidHandler() {
        return fluidHandler;
    }

    /** The handler a pipe on {@code side} sees (Routed rows limit where each lane can be drained). */
    public IFluidHandler fluidHandler(@Nullable net.minecraft.core.Direction side) {
        return fluidHandler;
    }

    public State state() {
        if (stalled)
            return State.STALLED;
        if (!active || (!running && !needsHeat))
            return State.IDLE;
        return needsHeat ? State.NEEDS_HEAT : State.RUNNING;
    }

    /** Progress of the current cycle, 0 to 100. */
    public int progressPercent() {
        return !active || recipeTime <= 0 ? 0 : Math.min(100, (int) (progress * 100 / recipeTime));
    }

    /** Output tank fill, 0 to 15. */
    public int comparatorSignal() {
        return output.isEmpty() ? 0 : 1 + output.getFluidAmount() * 14 / output.getCapacity();
    }

    public void requestHeatScan() {
        heatScanRequested = true;
    }

    @Override
    public HeatCondition heatDemand() {
        return lastRecipe == null || stalled ? HeatCondition.NONE : lastRecipe.heat();
    }

    private void markDirty() {
        dirty = true;
        setChanged();
    }

    // ---- Heat ---------------------------------------------------------------------------------------------------

    @Override
    public void lazyTick() {
        super.lazyTick();
        if (level != null && !level.isClientSide)
            heatScanRequested = true;
    }

    private void scanHeat() {
        HeatLevel found = sampleHeat();
        if (found == heat)
            return;
        heat = found;
        recheck = true;
        markDirty();
        heatChanged();
    }

    /** Where the heat comes from: the block below. Row lanes read their master's instead. */
    protected HeatLevel sampleHeat() {
        return BlazeBurnerBlock.getHeatLevelOf(level.getBlockState(worldPosition.below()));
    }

    /** Called after the heat level changed (the Parallel master tells its lanes). */
    protected void heatChanged() {}

    public HeatLevel heatLevel() {
        return heat;
    }

    public int batch() {
        return batch;
    }

    // ---- Processing ---------------------------------------------------------------------------------------------

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        if (heatScanRequested) {
            heatScanRequested = false;
            scanHeat();
        }
        if (dirty && level.getGameTime() % 5 == 0) {
            dirty = false;
            sendData();
        }

        QuicksilverRefiningRecipe recipe = findRecipe();
        if (recipe == null) {
            setFlags(false, false, false);
            return;
        }
        if (!recipe.heat().testBlazeBurner(heat)) {
            setFlags(true, false, false);
            return;
        }

        int time = recipe.time();
        int needed = recipe.fluidInput().amount() * batch;
        if (batch > 1 && progress <= 0 && input.getFluidAmount() < needed) {
            // A bulk cycle starts only with its whole input in the tank.
            setFlags(false, false, false);
            return;
        }
        if (progress < time) {
            float factor = heat == HeatLevel.SEETHING ? SUPERHEATED_FACTOR : 1f;
            progress = Math.min(time, progress + speed * factor
                * com.more_recipes.even_more_recipes.fluids.coil.CondensingCoils.speed(level, worldPosition));
        }
        int percent = progressPercent();
        if (percent != shownPercent) {
            shownPercent = percent;
            markDirty();
        }
        if (progress < time) {
            setFlags(false, false, true);
            return;
        }

        FluidStack result = batch == 1 ? recipe.fluidResult() : recipe.fluidResult().copyWithAmount(recipe.fluidResult().getAmount() * batch);
        if (output.fill(result, IFluidHandler.FluidAction.SIMULATE) == result.getAmount()
            && input.drain(needed, IFluidHandler.FluidAction.SIMULATE).getAmount() == needed) {
            input.drain(needed, IFluidHandler.FluidAction.EXECUTE);
            output.fill(result, IFluidHandler.FluidAction.EXECUTE);
            progress = 0;
            setFlags(false, false, true);
        } else {
            // Output is full: keep the progress and try again every tick.
            setFlags(false, true, false);
        }
    }

    private void setFlags(boolean needsHeat, boolean stalled, boolean running) {
        if (this.needsHeat == needsHeat && this.stalled == stalled && this.running == running)
            return;
        this.needsHeat = needsHeat;
        this.stalled = stalled;
        this.running = running;
        markDirty();
        BlockState state = getBlockState();
        if (state.getValue(MercuryStillBlock.DISTILLING) != running)
            level.setBlock(worldPosition, state.setValue(MercuryStillBlock.DISTILLING, running), 3);
    }

    private void setRecipe(@Nullable QuicksilverRefiningRecipe recipe) {
        if (recipe == lastRecipe)
            return;
        lastRecipe = recipe;
        progress = 0;
        recipeTime = recipe == null ? 0 : recipe.time();
        active = recipe != null;
        markDirty();
    }

    private static boolean matches(QuicksilverRefiningRecipe recipe, FluidStack stack) {
        return !stack.isEmpty() && recipe.fluidInput().test(stack);
    }

    /** The recipe the input tank satisfies, preferring one whose heat is met; searches again only after a change. */
    private @Nullable QuicksilverRefiningRecipe findRecipe() {
        FluidStack fluid = input.getFluid();
        if (fluid.isEmpty()) {
            setRecipe(null);
            return null;
        }
        if (lastRecipe != null && matches(lastRecipe, fluid) && (!recheck || lastRecipe.heat().testBlazeBurner(heat)))
            return lastRecipe;
        if (lastRecipe == null && !recheck)
            return null;
        recheck = false;
        QuicksilverRefiningRecipe found = null;
        for (RecipeHolder<QuicksilverRefiningRecipe> holder : recipes()) {
            QuicksilverRefiningRecipe candidate = holder.value();
            if (!matches(candidate, fluid))
                continue;
            if (candidate.heat().testBlazeBurner(heat)) {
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
    private static List<RecipeHolder<QuicksilverRefiningRecipe>> cachedRecipes = List.of();

    private List<RecipeHolder<QuicksilverRefiningRecipe>> recipes() {
        RecipeManager manager = level.getRecipeManager();
        if (manager != cachedManager) {
            cachedRecipes = manager.getAllRecipesFor(
                RedstoneSynthesis.QUICKSILVER_REFINING.<SingleRecipeInput, QuicksilverRefiningRecipe>getType());
            cachedManager = manager;
        }
        return cachedRecipes;
    }

    private boolean isRecipeFluid(FluidStack fluid) {
        if (level == null || fluid.isEmpty())
            return false;
        for (RecipeHolder<QuicksilverRefiningRecipe> holder : recipes())
            if (holder.value().fluidInput().ingredient().test(fluid))
                return true;
        return false;
    }

    // ---- Block entity plumbing ----------------------------------------------------------------------------------

    @Override
    public void invalidate() {
        super.invalidate();
        invalidateCapabilities();
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.putFloat("Progress", progress);
        compound.putInt("RecipeTime", recipeTime);
        compound.putBoolean("Active", active);
        compound.putBoolean("Stalled", stalled);
        compound.putBoolean("Running", running);
        compound.putBoolean("NeedsHeat", needsHeat);
        compound.putInt("HeatLevel", heat.ordinal());
        compound.put("Input", input.writeToNBT(registries, new CompoundTag()));
        compound.put("Output", output.writeToNBT(registries, new CompoundTag()));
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
        heat = levels[Math.max(0, Math.min(levels.length - 1, compound.getInt("HeatLevel")))];
        input.readFromNBT(registries, compound.getCompound("Input"));
        output.readFromNBT(registries, compound.getCompound("Output"));
        recheck = true;
        heatScanRequested = true;
        super.read(compound, registries, clientPacket);
    }

    // ---- Goggles ------------------------------------------------------------------------------------------------

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        Component status = switch (state()) {
            case RUNNING -> Component.translatable("createevenmorerecipes.mercury_still.state.running", progressPercent());
            case STALLED -> Component.translatable("createevenmorerecipes.mercury_still.state.stalled");
            case NEEDS_HEAT -> Component.translatable("createevenmorerecipes.mercury_still.state.needs_heat");
            case IDLE -> Component.translatable("createevenmorerecipes.mercury_still.state.idle");
        };
        tooltip.add(line(Component.translatable("createevenmorerecipes.mercury_still.state", status.copy().withStyle(stateColour())),
            ChatFormatting.GRAY));
        tooltip.add(line(Component.translatable("createevenmorerecipes.mercury_still.heat",
            Component.translatable("createevenmorerecipes.mercury_still.heat." + heatKey())), ChatFormatting.GRAY));
        com.more_recipes.even_more_recipes.fluids.coil.CondensingCoils.addGoggleLine(tooltip, level, worldPosition, "mercury_still");
        containedFluidTooltip(tooltip, isPlayerSneaking, fluidHandler);
        return true;
    }

    private String heatKey() {
        if (heat == HeatLevel.SEETHING)
            return "superheated";
        return HeatCondition.HEATED.testBlazeBurner(heat) ? "heated" : "none";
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

    // ---- Capabilities -------------------------------------------------------------------------------------------

    /** Two tanks: [0] input, [1] output. */
    private class StillFluidHandler implements IFluidHandler {

        private boolean accepts(FluidStack stack) {
            if (stack.isEmpty())
                return false;
            if (!input.isEmpty())
                return FluidStack.isSameFluidSameComponents(input.getFluid(), stack);
            return isRecipeFluid(stack);
        }

        /** Input no recipe takes (e.g. after a reload) can be drained so it never jams. */
        private boolean inputStuck() {
            return !input.isEmpty() && !isRecipeFluid(input.getFluid());
        }

        @Override
        public int getTanks() {
            return 2;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return tank == 0 ? input.getFluid() : output.getFluid();
        }

        @Override
        public int getTankCapacity(int tank) {
            return tank == 0 ? input.getCapacity() : output.getCapacity();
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
            FluidStack drained = output.drain(resource, action);
            if (!drained.isEmpty())
                return drained;
            return inputStuck() ? input.drain(resource, action) : FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            FluidStack drained = output.drain(maxDrain, action);
            if (!drained.isEmpty())
                return drained;
            return inputStuck() ? input.drain(maxDrain, action) : FluidStack.EMPTY;
        }
    }
}
