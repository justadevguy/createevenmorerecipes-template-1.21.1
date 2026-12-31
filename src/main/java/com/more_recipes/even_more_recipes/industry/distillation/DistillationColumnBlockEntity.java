package com.more_recipes.even_more_recipes.industry.distillation;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.fluids.cold.ColdDemander;
import com.more_recipes.even_more_recipes.fluids.cold.ColdLevel;
import com.more_recipes.even_more_recipes.gasworks.pressure.PressureLevel;
import com.more_recipes.even_more_recipes.ore_processing.ProcessingOutputs;
import com.more_recipes.even_more_recipes.ore_processing.autoclave.AutoclaveHeat;
import com.more_recipes.even_more_recipes.util.OutputOnlyItemHandler;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.item.ItemHelper;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The Distillation Column's base, the controller of the tower (recipe type {@code createevenmorerecipes:distilling}).
 * <p>
 * <b>Tower.</b> {@link DistillationLevel}s (Distillation Segments and other kinds) stacked directly on the base are
 * its levels, counted upward and stopping at the first block entity that isn't a level that {@linkplain
 * DistillationLevel#fitsTower fits} this base, at most {@value DistillingRecipe#MAX_LEVELS}. The scan runs on lazy
 * ticks (10), neighbour changes and when a cycle ends, and its result is cached: nothing scans the world per tick.
 * A fluid result goes into the tank of the level its recipe names ({@link DistillingRecipe#levelOf}); a result whose
 * level has no segment is simply not produced (a taller tower unlocks more outputs), and an item result is produced
 * only if the tower is at least as tall as {@link DistillingRecipe#itemLevelOf} asks.
 * <p>
 * <b>Heat.</b> Not kinetic: the heat of the block below is read on lazy ticks and neighbour changes, as the Autoclave
 * does ({@link AutoclaveHeat}). A recipe whose heat isn't met never makes progress or consumes; among the recipes the
 * input matches, the hottest one the heat satisfies is run (ultra, superheated, heated, none).
 * <p>
 * <b>Cold.</b> A recipe may need a Cold Plate ({@link ColdLevel}) instead of heat: the best plate on the 4 horizontal sides
 * and below is scanned with the heat, and the column is a {@link ColdDemander} so the plate drains only while there is work.
 * <p>
 * <b>Speed.</b> Progress per tick is {@link #baseSpeed()} x reflux x (1 + level bonus). Reflux is
 * {@value #REFLUX_PER_LEVEL} per spare level (levels above the recipe's top fraction), at most
 * {@value #MAX_REFLUX_LEVELS} levels; the level bonus is the sum of the levels' {@link DistillationLevel#speedBonus()}
 * capped at {@value #MAX_LEVEL_BONUS}. A cycle runs up to {@link #maxRunsPerCycle()} runs.
 * <p>
 * <b>Stall rule.</b> A run completes only if every result that is produced fits (each fluid in its level's tank, the
 * items in the {@value #OUTPUT_SLOTS}-slot buffer); otherwise it stalls at full progress without consuming anything
 * until there is room. A cycle with several runs stops at the first run that doesn't fit.
 * <p>
 * The input tank ({@value #TANK_CAPACITY} mB, or what a subclass passes) is fill-only and takes only fluids some
 * recipe uses (one that no recipe takes anymore, e.g. after a reload, may be drained so it never jams); the item
 * handler is extract-only. The hooks {@link #maxRunsPerCycle()}, {@link #baseSpeed()} and {@link #isCompressed()}
 * and the protected constructor are for a compressed subclass.
 */
public class DistillationColumnBlockEntity extends SmartBlockEntity
    implements IHaveGoggleInformation, com.more_recipes.even_more_recipes.industry.exchanger.HeatDemander,
    ColdDemander {

    public static final int TANK_CAPACITY = 4000;
    public static final int OUTPUT_SLOTS = 9;
    /** Speed gained per spare level (a level above the recipe's top fraction), as a fraction of the base speed: 0.15 = +15%. */
    public static final float REFLUX_PER_LEVEL = 0.15f;
    /** How many spare levels count for reflux (4 x 15% = +60%). */
    public static final int MAX_REFLUX_LEVELS = 4;
    /** The most the levels' {@link DistillationLevel#speedBonus()} can add together (0.5 = +50%). */
    public static final float MAX_LEVEL_BONUS = 0.5f;

    public final FluidTank input;
    public final ItemStackHandler outputInv = new ItemStackHandler(OUTPUT_SLOTS) {
        @Override
        protected void onContentsChanged(int slot) {
            dirty = true;
            setChanged();
        }
    };
    private final IFluidHandler fluidHandler = new InputTank();
    private final IItemHandler itemHandler = new OutputOnlyItemHandler(outputInv);

    private float progress;
    private boolean stalled;
    private boolean running;
    private boolean needsHeat;
    private int levels;
    /** The sum of the levels' speed bonuses, capped; synced for goggles. */
    private float levelBonus;
    /** The level block entities found by the last scan, level 1 first (server only). */
    private final List<DistillationLevel> tower = new ArrayList<>();
    private AutoclaveHeat heat = AutoclaveHeat.NONE;
    /** The best Cold Plate on the 4 horizontal sides and below, cached with the heat scan. */
    private ColdLevel cold = ColdLevel.NONE;
    /** The best Pressure Booster on the 4 horizontal sides, cached with the heat scan. */
    private PressureLevel pressure = PressureLevel.NONE;
    /** True while a level of the tower provides vacuum (Oil Works Vacuum Segment), from the last tower scan. */
    private boolean vacuum;
    /** The active recipe's id (synced, so goggles can name it on the client). */
    private @Nullable ResourceLocation recipeId;
    private @Nullable DistillingRecipe recipe;
    private boolean dirty;
    private boolean scanRequested = true;
    private boolean recheck = true;

    public DistillationColumnBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        this(type, pos, state, TANK_CAPACITY);
    }

    /** For a compressed subclass: the input tank holds {@code inputCapacity} mB. */
    protected DistillationColumnBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, int inputCapacity) {
        super(type, pos, state);
        setLazyTickRate(10);
        input = new FluidTank(inputCapacity) {
            @Override
            protected void onContentsChanged() {
                recheck = true;
                dirty = true;
                setChanged();
                if (level != null && !level.isClientSide)
                    level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
            }
        };
    }

    // ---- Extension hooks (for a compressed column) ---------------------------------------------------------------

    /** How many runs one finished cycle may complete (each only if its input and outputs are there). Default 1. */
    protected int maxRunsPerCycle() {
        return 1;
    }

    /** The speed of this column before reflux and level bonuses: progress per tick. Default 1. */
    protected float baseSpeed() {
        return 1;
    }

    /** The tallest tower this base counts (a Pot Still counts fewer). Default {@value DistillingRecipe#MAX_LEVELS}. */
    protected int maxTowerLevels() {
        return DistillingRecipe.MAX_LEVELS;
    }

    /** True for a compressed base, which only accepts levels that {@linkplain DistillationLevel#fitsTower fit} it. */
    public boolean isCompressed() {
        return false;
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public IFluidHandler fluidHandler() {
        return fluidHandler;
    }

    public IItemHandler itemHandler() {
        return itemHandler;
    }

    /** What the column is doing, for goggles. */
    public enum State { IDLE, RUNNING, STALLED, NEEDS_HEAT }

    public State state() {
        if (recipeId == null)
            return State.IDLE;
        if (stalled)
            return State.STALLED;
        if (needsHeat)
            return State.NEEDS_HEAT;
        return running ? State.RUNNING : State.IDLE;
    }

    /** The number of levels in the tower (0 to {@value DistillingRecipe#MAX_LEVELS}), as last scanned. */
    public int levels() {
        return levels;
    }

    public AutoclaveHeat heat() {
        return heat;
    }

    /** The cold of the Cold Plates beside and below the column, as last scanned. */
    public ColdLevel cold() {
        return cold;
    }

    /** True if the tower holds an active Vacuum Segment, as last scanned. */
    public PressureLevel pressure() {
        return pressure;
    }

    /** True if the active recipe waits for more pressure. */
    public boolean needsPressure() {
        DistillingRecipe active = activeRecipe();
        return active != null && !pressure.satisfies(active.pressure());
    }

    public boolean hasVacuum() {
        return vacuum;
    }

    /** True if the active recipe waits for a Vacuum Segment (and its heat is met). */
    public boolean needsVacuum() {
        DistillingRecipe active = activeRecipe();
        return active != null && active.vacuum() && !vacuum && active.heatSatisfied(heat);
    }

    /** True if the active recipe waits for a Cold Plate rather than for heat. */
    public boolean needsCold() {
        DistillingRecipe active = activeRecipe();
        return active != null && active.isCold();
    }

    public int progressPercent() {
        DistillingRecipe active = activeRecipe();
        return active == null ? 0 : Math.min(100, (int) (progress * 100 / active.time()));
    }

    /** The levels above the active recipe's top fraction that count for reflux (0 to {@value #MAX_REFLUX_LEVELS}). */
    public int spareLevels() {
        DistillingRecipe active = activeRecipe();
        return active == null ? 0 : Math.min(Math.max(levels - active.topLevel(), 0) + extraReflux, MAX_REFLUX_LEVELS);
    }

    /** The reflux speed bonus as a fraction (0 to {@code REFLUX_PER_LEVEL x MAX_REFLUX_LEVELS}). */
    public float refluxBonus() {
        return REFLUX_PER_LEVEL * spareLevels();
    }

    /** The levels' summed speed bonus as a fraction, capped at {@value #MAX_LEVEL_BONUS}. */
    public float levelBonus() {
        return levelBonus;
    }

    /** Asks for a new look at the burner below and the segments above (a neighbour changed). */
    public void requestScan() {
        scanRequested = true;
    }

    // ---- Tower and heat ---------------------------------------------------------------------------------------

    /**
     * What a Heat Exchanger below must supply: the active recipe's heat, so the exchanger burns fuel only while there
     * is work. NONE when idle or stalled, and for Ultra recipes (no exchanger fuel gives Ultra heat).
     */
    @Override
    public com.simibubi.create.content.processing.recipe.HeatCondition heatDemand() {
        DistillingRecipe current = recipe;
        if (current == null || stalled || current.ultra() || current.isCold() || input.isEmpty())
            return com.simibubi.create.content.processing.recipe.HeatCondition.NONE;
        return current.heat();
    }

    /** What a Cold Plate beside the column must supply: the active recipe's cold, so a plate drains only while there is work. */
    @Override
    public ColdLevel coldDemand() {
        DistillingRecipe current = recipe;
        if (current == null || stalled || input.isEmpty())
            return ColdLevel.NONE;
        return current.cold();
    }

    @Override
    public void lazyTick() {
        super.lazyTick();
        if (level != null && !level.isClientSide)
            scanRequested = true;
    }

    private void scan() {
        AutoclaveHeat found = AutoclaveHeat.of(level.getBlockState(worldPosition.below()));
        if (!found.equals(heat)) {
            heat = found;
            recheck = true;
            markDirty();
        }
        ColdLevel foundCold = ColdLevel.around(level, worldPosition,
            Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST, Direction.DOWN);
        if (foundCold != cold) {
            cold = foundCold;
            recheck = true;
            markDirty();
        }
        PressureLevel foundPressure = PressureLevel.around(level, worldPosition);
        if (foundPressure != pressure) {
            pressure = foundPressure;
            recheck = true;
            markDirty();
        }
        scanTower();
    }

    /**
     * Finds the levels directly above the base: consecutive {@link DistillationLevel} block entities that fit this
     * base, up to {@value DistillingRecipe#MAX_LEVELS}. Caches them with the summed speed bonus.
     */
    private void scanTower() {
        tower.clear();
        boolean compressed = isCompressed();
        float bonus = 0;
        boolean foundVacuum = false;
        boolean foundReboil = false;
        boolean foundPause = false;
        int foundReflux = 0;
        for (int k = 1; k <= maxTowerLevels(); k++) {
            if (!(level.getBlockEntity(worldPosition.above(k)) instanceof DistillationLevel next) || !next.fitsTower(compressed))
                break;
            tower.add(next);
            bonus += next.speedBonus();
            foundVacuum |= next.providesVacuum();
            foundReboil |= next.reboils();
            foundPause |= next.pausesColumn();
            foundReflux += next.extraRefluxLevels();
        }
        paused = foundPause;
        if (foundReboil != reboil || foundReflux != extraReflux) {
            reboil = foundReboil;
            extraReflux = foundReflux;
            recheck = true;
        }
        bonus = Math.min(bonus, MAX_LEVEL_BONUS);
        if (tower.size() != levels || bonus != levelBonus || foundVacuum != vacuum) {
            levels = tower.size();
            levelBonus = bonus;
            if (foundVacuum != vacuum) {
                vacuum = foundVacuum;
                recheck = true;
            }
            markDirty();
        }
    }

    /** True while a Reboiler Segment is in the tower: Heated fuel can run Superheated recipes, slower. */
    /** True while a Column Controller in the tower has a redstone signal: the column does nothing. */
    private boolean paused;
    private boolean reboil;
    /** Extra reflux levels from Pump-Around Segments (a short tower still gets reflux). */
    private int extraReflux;
    /** Speed multiplier of a recipe that only runs thanks to the Reboiler. */
    public static final float REBOIL_PENALTY = 0.6f;

    /** The heat the recipe checks: the burner's, lifted from Heated to Superheated by a Reboiler Segment. */
    private AutoclaveHeat effectiveHeat() {
        if (reboil && heat.level() == com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel.KINDLED && !heat.ultra())
            return new AutoclaveHeat(com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel.SEETHING, false);
        return heat;
    }

    /** The level k of the tower (1 = just above the base) from the last scan, or null. Clients look the block up. */
    private @Nullable DistillationLevel levelAt(int k) {
        if (level == null || k < 1 || k > DistillingRecipe.MAX_LEVELS)
            return null;
        if (level.isClientSide)
            return level.getBlockEntity(worldPosition.above(k)) instanceof DistillationLevel found ? found : null;
        if (k > tower.size())
            return null;
        DistillationLevel found = tower.get(k - 1);
        if (found instanceof BlockEntity be && be.isRemoved()) {
            scanRequested = true;
            return null;
        }
        return found;
    }

    /** The tank of tower level k (1 = just above the base), or null if there is no level there. */
    public @Nullable FluidTank levelTank(int k) {
        DistillationLevel found = levelAt(k);
        return found == null ? null : found.outputTank();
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
        if (scanRequested) {
            scanRequested = false;
            scan();
        }
        if (dirty && level.getGameTime() % 5 == 0) {
            dirty = false;
            sendData();
        }

        if (paused) {
            setFlags(false, false, false);
            return;
        }
        DistillingRecipe current = findRecipe();
        if (current == null) {
            setFlags(false, false, false);
            return;
        }
        if (!current.conditionsSatisfied(effectiveHeat(), cold, vacuum, pressure)) {
            setFlags(false, false, true);
            return;
        }
        int time = current.time();
        if (progress < time) {
            progress = Math.min(time, progress + speed(current));
            setFlags(false, true, false);
            if (progress < time)
                return;
            // The cycle just finished: look at the tower again so the outputs go to what is there now.
            scan();
        }
        if (complete(current)) {
            progress = 0;
            setFlags(false, true, false);
        } else {
            setFlags(true, false, false);
        }
    }

    /** Progress per tick: base speed x reflux x (1 + level bonus). */
    private float speed(DistillingRecipe current) {
        int spare = Math.min(Math.max(levels - current.topLevel(), 0) + extraReflux, MAX_REFLUX_LEVELS);
        float penalty = reboil && !current.conditionsSatisfied(heat, cold, vacuum, pressure) ? REBOIL_PENALTY : 1;
        return baseSpeed() * (1 + REFLUX_PER_LEVEL * spare) * (1 + levelBonus) * penalty;
    }

    /** Wisps of vapour from the top of the tower while it runs. */
    private void clientTick() {
        if (!running || level.getGameTime() % 8 != 0)
            return;
        var random = level.random;
        double x = worldPosition.getX() + 0.3 + random.nextDouble() * 0.4;
        double z = worldPosition.getZ() + 0.3 + random.nextDouble() * 0.4;
        level.addParticle(ParticleTypes.CLOUD, x, worldPosition.getY() + levels + 1.05, z, 0, 0.04, 0);
    }

    private void setFlags(boolean stalled, boolean running, boolean needsHeat) {
        if (this.stalled == stalled && this.running == running && this.needsHeat == needsHeat)
            return;
        this.stalled = stalled;
        this.running = running;
        this.needsHeat = needsHeat;
        markDirty();
    }

    private void markDirty() {
        dirty = true;
        setChanged();
    }

    private void setRecipe(@Nullable RecipeHolder<DistillingRecipe> holder) {
        DistillingRecipe value = holder == null ? null : holder.value();
        if (value == recipe)
            return;
        recipe = value;
        recipeId = holder == null ? null : holder.id();
        progress = 0;
        markDirty();
    }

    /**
     * The recipe the input tank satisfies: the most demanding one whose heat or cold is met (ultra, superheated,
     * heated, none; or the cold level), or the first match if none is met (it then waits for heat or cold). Searches again only after the input or the heat
     * changed, or once the current recipe no longer matches.
     */
    private @Nullable DistillingRecipe findRecipe() {
        FluidStack fluid = input.getFluid();
        if (fluid.isEmpty()) {
            setRecipe(null);
            return null;
        }
        if (!recheck && (recipe == null || recipe.matches(fluid)))
            return recipe;
        recheck = false;
        RecipeHolder<DistillingRecipe> found = null;
        boolean foundSatisfied = false;
        for (RecipeHolder<DistillingRecipe> holder : recipes()) {
            DistillingRecipe candidate = holder.value();
            if (!candidate.matches(fluid))
                continue;
            boolean satisfied = candidate.conditionsSatisfied(effectiveHeat(), cold, vacuum, pressure);
            if (found == null || (satisfied && (!foundSatisfied || candidate.rank() > found.value().rank()))
                || (!satisfied && !foundSatisfied && candidate.pressure().ordinal() < found.value().pressure().ordinal())) {
                found = holder;
                foundSatisfied = satisfied;
            }
        }
        setRecipe(found);
        return recipe;
    }

    private static @Nullable RecipeManager cachedManager;
    private static List<RecipeHolder<DistillingRecipe>> cachedRecipes = List.of();

    private List<RecipeHolder<DistillingRecipe>> recipes() {
        RecipeManager manager = level.getRecipeManager();
        if (manager != cachedManager) {
            cachedRecipes = manager.getAllRecipesFor(Distillation.DISTILLING.<SingleRecipeInput, DistillingRecipe>getType());
            cachedManager = manager;
        }
        return cachedRecipes;
    }

    /** The active recipe on either side (the client resolves the synced id). */
    private @Nullable DistillingRecipe activeRecipe() {
        if (recipe != null || recipeId == null || level == null)
            return recipe;
        return level.getRecipeManager().byKey(recipeId)
            .map(holder -> holder.value() instanceof DistillingRecipe r ? r : null).orElse(null);
    }

    private boolean isRecipeFluid(FluidStack fluid) {
        if (level == null || fluid.isEmpty())
            return false;
        for (RecipeHolder<DistillingRecipe> holder : recipes())
            if (holder.value().takes(fluid))
                return true;
        return false;
    }

    /**
     * Finishes a cycle: up to {@link #maxRunsPerCycle()} runs, each only if the input still matches and every
     * produced result fits. Returns whether at least one run completed (otherwise the column waits at full progress).
     */
    private boolean complete(DistillingRecipe current) {
        int runs = 0;
        boolean topFraction = false;
        int max = Math.max(1, maxRunsPerCycle());
        while (runs < max) {
            int result = runOnce(current);
            if (result < 0)
                break;
            runs++;
            topFraction |= result == 1;
        }
        if (runs == 0)
            return false;
        for (DistillationLevel lv : tower)
            lv.onRunCompleted(this, runs);
        if (topFraction)
            Distillation.FULL_COLUMN_TRIGGER.get().triggerNear(level, worldPosition);
        if (current.isCracking())
            Distillation.CRACKING_TRIGGER.get().triggerNear(level, worldPosition);
        if (levels - current.topLevel() >= MAX_REFLUX_LEVELS)
            Distillation.MAX_REFLUX_TRIGGER.get().triggerNear(level, worldPosition);
        markDirty();
        return true;
    }

    /**
     * One run: -1 if it can't happen (input missing or something doesn't fit, nothing consumed), 1 if it put a
     * fraction into the top level ({@value DistillingRecipe#MAX_LEVELS}), 0 otherwise.
     */
    private int runOnce(DistillingRecipe current) {
        if (!current.matches(input.getFluid()))
            return -1;
        List<FluidStack> results = current.getFluidResults();
        List<FluidTank> targets = new ArrayList<>(results.size());
        for (int i = 0; i < results.size(); i++) {
            FluidStack result = results.get(i);
            FluidTank tank = levelTank(current.levelOf(i));
            targets.add(tank);
            if (tank != null && tank.fill(result.copy(), IFluidHandler.FluidAction.SIMULATE) < result.getAmount())
                return -1;
        }
        List<ProcessingOutput> producible = new ArrayList<>(2);
        List<ProcessingOutput> rollable = current.getRollableResults();
        for (int j = 0; j < rollable.size(); j++)
            if (current.itemLevelOf(j) <= levels)
                producible.add(rollable.get(j));
        List<ItemStack> items = current.rollResults(producible, level.random);
        if (!ProcessingOutputs.itemsFit(outputInv, items))
            return -1;

        input.drain(current.input().amount(), IFluidHandler.FluidAction.EXECUTE);
        int top = 0;
        for (int i = 0; i < results.size(); i++) {
            FluidTank tank = targets.get(i);
            if (tank == null)
                continue;
            tank.fill(results.get(i).copy(), IFluidHandler.FluidAction.EXECUTE);
            if (current.levelOf(i) == DistillingRecipe.MAX_LEVELS)
                top = 1;
        }
        for (ItemStack stack : items)
            ItemHandlerHelper.insertItemStacked(outputInv, stack, false);
        return top;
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
        compound.putBoolean("Running", running);
        compound.putBoolean("NeedsHeat", needsHeat);
        compound.putInt("Levels", levels);
        compound.putFloat("LevelBonus", levelBonus);
        compound.putInt("HeatLevel", heat.level().ordinal());
        compound.putBoolean("HeatUltra", heat.ultra());
        compound.putInt("ColdLevel", cold.ordinal());
        compound.putBoolean("Vacuum", vacuum);
        compound.putInt("Pressure", pressure.ordinal());
        if (recipeId != null)
            compound.putString("Recipe", recipeId.toString());
        compound.put("Input", input.writeToNBT(registries, new CompoundTag()));
        compound.put("Items", outputInv.serializeNBT(registries));
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        // An old save holds an int: getFloat reads any numeric tag.
        progress = compound.getFloat("Progress");
        stalled = compound.getBoolean("Stalled");
        running = compound.getBoolean("Running");
        needsHeat = compound.getBoolean("NeedsHeat");
        levels = compound.getInt("Levels");
        levelBonus = compound.getFloat("LevelBonus");
        HeatLevel[] heatLevels = HeatLevel.values();
        heat = new AutoclaveHeat(heatLevels[Math.max(0, Math.min(heatLevels.length - 1, compound.getInt("HeatLevel")))],
            compound.getBoolean("HeatUltra"));
        cold = ColdLevel.byOrdinal(compound.getInt("ColdLevel"));
        vacuum = compound.getBoolean("Vacuum");
        pressure = PressureLevel.byOrdinal(compound.getInt("Pressure"));
        ResourceLocation id = compound.contains("Recipe") ? ResourceLocation.tryParse(compound.getString("Recipe")) : null;
        if (clientPacket) {
            recipeId = id;
        } else {
            // The server finds the recipe again on its first tick; keep the progress if it is the same one.
            recipeId = null;
            recipe = null;
            pendingId = id;
        }
        input.readFromNBT(registries, compound.getCompound("Input"));
        outputInv.deserializeNBT(registries, compound.getCompound("Items"));
        recheck = true;
        scanRequested = true;
        super.read(compound, registries, clientPacket);
    }

    /** The recipe saved with the world: its progress is kept if the first search finds it again. */
    private @Nullable ResourceLocation pendingId;

    @Override
    public void onLoad() {
        super.onLoad();
        if (level == null || level.isClientSide || pendingId == null)
            return;
        float saved = progress;
        ResourceLocation id = pendingId;
        pendingId = null;
        level.getRecipeManager().byKey(id).ifPresent(holder -> {
            if (holder.value() instanceof DistillingRecipe r) {
                recipe = r;
                recipeId = id;
                progress = Math.min(saved, r.time());
            }
        });
    }

    // ---- Goggles ----------------------------------------------------------------------------------------------

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        DistillingRecipe active = activeRecipe();

        MutableComponent status = switch (state()) {
            case RUNNING -> Component.translatable("createevenmorerecipes.distillation.running", progressPercent())
                .withStyle(ChatFormatting.GREEN);
            case STALLED -> Component.translatable("createevenmorerecipes.distillation.stalled").withStyle(ChatFormatting.RED);
            case NEEDS_HEAT -> active != null && active.isCold()
                ? Component.translatable("createevenmorerecipes.distillation.needs_cold",
                    Component.translatable("createevenmorerecipes.cold." + active.cold().key())).withStyle(ChatFormatting.RED)
                : needsVacuum() ? Component.translatable("createevenmorerecipes.distillation.needs_vacuum").withStyle(ChatFormatting.RED)
                : needsPressure() && active != null ? Component.translatable("createevenmorerecipes.distillation.needs_pressure",
                    Component.translatable("createevenmorerecipes.pressure." + active.pressure().key())).withStyle(ChatFormatting.RED)
                : Component.translatable("createevenmorerecipes.distillation.needs_heat",
                active == null ? "" : active.ultra()
                    ? Component.translatable("createevenmorerecipes.autoclave.heat.ultra")
                    : CreateLang.translateDirect(active.getRequiredHeat().getTranslationKey()))
                .withStyle(ChatFormatting.RED);
            default -> Component.translatable("createevenmorerecipes.distillation.idle").withStyle(ChatFormatting.GRAY);
        };
        tooltip.add(line(status));

        if (active != null && !active.getFluidResults().isEmpty()) {
            MutableComponent products = Component.empty();
            List<FluidStack> results = active.getFluidResults();
            for (int i = 0; i < results.size(); i++) {
                if (i > 0)
                    products.append(", ");
                products.append(results.get(i).getHoverName());
            }
            tooltip.add(line(Component.translatable("createevenmorerecipes.distillation.recipe",
                active.input().ingredient().getStacks().length == 0 ? Component.literal("?")
                    : active.input().ingredient().getStacks()[0].getHoverName(), products).withStyle(ChatFormatting.GRAY)));
            if (active.topLevel() > levels)
                tooltip.add(line(Component.translatable("createevenmorerecipes.distillation.too_short", active.topLevel())
                    .withStyle(ChatFormatting.GOLD)));
        }

        if (active != null && active.isCold())
            tooltip.add(line(Component.translatable("createevenmorerecipes.distillation.cold",
                Component.translatable("createevenmorerecipes.cold." + cold.key())).withStyle(ChatFormatting.AQUA)));
        else
            tooltip.add(line(Component.translatable("createevenmorerecipes.distillation.heat",
                Component.translatable("createevenmorerecipes.autoclave.heat." + heat.key())).withStyle(ChatFormatting.GRAY)));
        if (pressure != PressureLevel.NONE)
            tooltip.add(line(Component.translatable("createevenmorerecipes.chem.pressure",
                Component.translatable("createevenmorerecipes.pressure." + pressure.key())).withStyle(ChatFormatting.AQUA)));
        if (vacuum || (active != null && active.vacuum()))
            tooltip.add(line(Component.translatable(vacuum ? "createevenmorerecipes.distillation.vacuum_on"
                : "createevenmorerecipes.distillation.vacuum_off").withStyle(vacuum ? ChatFormatting.AQUA : ChatFormatting.GOLD)));
        tooltip.add(line(Component.translatable("createevenmorerecipes.distillation.levels", levels,
            DistillingRecipe.MAX_LEVELS).withStyle(ChatFormatting.GRAY)));

        tooltip.add(line(Component.translatable("createevenmorerecipes.distillation.input", fluidText(input))
            .withStyle(ChatFormatting.GRAY)));
        int refluxPercent = Math.round(refluxBonus() * 100);
        if (refluxPercent > 0)
            tooltip.add(line(Component.translatable("createevenmorerecipes.distillation.reflux", refluxPercent)
                .withStyle(ChatFormatting.GREEN)));
        int levelPercent = Math.round(levelBonus * 100);
        if (levelPercent > 0)
            tooltip.add(line(Component.translatable("createevenmorerecipes.distillation.level_bonus", levelPercent)
                .withStyle(ChatFormatting.GREEN)));
        // Every level that exists, top down.
        for (int k = Math.min(levels, DistillingRecipe.MAX_LEVELS); k >= 1; k--) {
            FluidTank tank = levelTank(k);
            Component contents = tank == null
                ? Component.translatable("createevenmorerecipes.distillation.no_segment").withStyle(ChatFormatting.DARK_GRAY)
                : fluidText(tank);
            tooltip.add(line(Component.translatable("createevenmorerecipes.distillation.level", k, contents)
                .withStyle(ChatFormatting.GRAY)));
        }
        int stacks = 0;
        for (int slot = 0; slot < outputInv.getSlots(); slot++)
            if (!outputInv.getStackInSlot(slot).isEmpty())
                stacks++;
        if (stacks > 0)
            tooltip.add(line(Component.translatable("createevenmorerecipes.distillation.items", stacks, OUTPUT_SLOTS)
                .withStyle(ChatFormatting.GRAY)));
        return true;
    }

    private static Component fluidText(FluidTank tank) {
        if (tank.isEmpty())
            return Component.translatable("createevenmorerecipes.distillation.empty", tank.getCapacity())
                .withStyle(ChatFormatting.DARK_GRAY);
        return Component.empty().append(tank.getFluid().getHoverName())
            .append(" " + tank.getFluidAmount() + " / " + tank.getCapacity() + " mB").withStyle(ChatFormatting.AQUA);
    }

    private static MutableComponent line(Component text) {
        return Component.literal("    ").append(text);
    }

    // ---- Capabilities -----------------------------------------------------------------------------------------

    /** One fill-only tank: only fluids some recipe takes (or more of what it already holds). */
    private class InputTank implements IFluidHandler {

        private boolean accepts(FluidStack stack) {
            if (stack.isEmpty())
                return false;
            if (!input.isEmpty())
                return FluidStack.isSameFluidSameComponents(input.getFluid(), stack);
            return isRecipeFluid(stack);
        }

        private boolean stuck() {
            return !input.isEmpty() && !isRecipeFluid(input.getFluid());
        }

        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return input.getFluid();
        }

        @Override
        public int getTankCapacity(int tank) {
            return input.getCapacity();
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return accepts(stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return accepts(resource) ? input.fill(resource, action) : 0;
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return stuck() ? input.drain(resource, action) : FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return stuck() ? input.drain(maxDrain, action) : FluidStack.EMPTY;
        }
    }


    /**
     * Fills the input tank the way a pipe would (only a fluid some recipe takes, or more of what it holds). For the
     * Draw-off Valve's reflux mode; simulate first to ask whether it fits.
     *
     * @return how many mB went in (or would)
     */
    public int fillInput(FluidStack stack, IFluidHandler.FluidAction action) {
        return fluidHandler.fill(stack, action);
    }
}
