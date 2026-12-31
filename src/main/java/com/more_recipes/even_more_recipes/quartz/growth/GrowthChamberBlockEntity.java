package com.more_recipes.even_more_recipes.quartz.growth;

import java.util.List;

import com.more_recipes.even_more_recipes.industry.exchanger.HeatDemander;
import com.more_recipes.even_more_recipes.ore_processing.autoclave.AutoclaveHeat;
import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.createmod.catnip.animation.LerpedFloat;
import net.createmod.catnip.animation.LerpedFloat.Chaser;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Crystal Growth Chamber (Quartz update, Q1): a glass vessel on the Workshop machine base that grows a seed crystal
 * in a growth solution ({@code crystal_growing} recipes: 1 to 2 seed items and 250 to 500 mB of a
 * {@code #createevenmorerecipes:crystal_growth_solutions} fluid). It is turned by a shaft on its TOP (16 RPM or more)
 * and sits on a heater, whose heat it reads like the Autoclave ({@link AutoclaveHeat}): a recipe that needs more heat
 * than is there consumes nothing and waits ({@link State#NEEDS_HEAT}); {@code "ultra"} recipes need an Ultra-heated
 * Extreme Blaze Burner.
 * <p>
 * Base: 1 seed slot, 4 output slots, a 2000 mB fill-only tank. Compressed: 2x speed, 8000 mB, 8 output slots, up to 16
 * runs per cycle. {@code processing_time} is in ticks at 16 RPM (the Workshop scale). Machine Upgrades, Tuning Crystals
 * and Lubrication apply through the Workshop base. It is a {@link HeatDemander}: a Lava Heater or Coke Firebox burns
 * only while the chamber has work.
 */
public class GrowthChamberBlockEntity extends WorkshopMachineBlockEntity<CrystalGrowingRecipe> implements HeatDemander {

    /** Stress per RPM (Compressed x8, Parallel x3). */
    public static final double STRESS_IMPACT = 4;
    public static final int TANK_CAPACITY = 2000;
    public static final int COMPRESSED_TANK_CAPACITY = 8000;
    public static final int SEED_SLOT = 0;
    public static final float MIN_RPM = 16;
    /** The seed and, for some recipes, one more item (a lattice). */
    public static final int INPUT_SLOTS = 2;
    public static final MachineLayout LAYOUT = MachineLayout.items(INPUT_SLOTS, 4).withInputTank(TANK_CAPACITY).withMinRpm(MIN_RPM);
    public static final MachineLayout COMPRESSED_LAYOUT = MachineLayout.items(INPUT_SLOTS, 8).withInputTank(COMPRESSED_TANK_CAPACITY)
        .withMaxRuns(MachineLayout.COMPRESSED_RUNS).withMinRpm(MIN_RPM);

    // Fields assigned after super(): Create's constructor runs addBehaviours first.
    private AutoclaveHeat heat = AutoclaveHeat.NONE;
    private boolean heatScanRequested = true;
    private boolean needsUltraClient;
    private boolean animInit;
    /** Client animation: the fluid height (0 to 1 of the tank) and the seed's growth (0 to 1 of the run). */
    public final LerpedFloat fluidLevel = LerpedFloat.linear().startWithValue(0);
    public final LerpedFloat growth = LerpedFloat.linear().startWithValue(0);

    public GrowthChamberBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state, compressed, compressed ? COMPRESSED_LAYOUT : LAYOUT);
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return CrystalGrowing.TYPE;
    }

    // ---- Heat ---------------------------------------------------------------------------------------------------

    /** The heat under the chamber as last scanned (synced to the client). */
    public AutoclaveHeat heat() {
        return heat;
    }

    /** Asks for a new look at the heater below (a neighbour changed). Done on the next tick. */
    public void requestHeatScan() {
        heatScanRequested = true;
    }

    @Override
    public void lazyTick() {
        super.lazyTick();
        heatScanRequested = true;
    }

    private void scanHeat() {
        AutoclaveHeat found = holdHeat(AutoclaveHeat.of(level.getBlockState(worldPosition.below())));
        if (found.equals(heat))
            return;
        heat = found;
        markDirty();
    }

    /** True if there is no recipe yet, or the heat under the chamber is enough for it. */
    private boolean heatOk() {
        return currentRecipe == null || currentRecipe.heatSatisfied(heat);
    }

    /** True if the recipe the chamber is waiting on needs Ultra heat (server: live; client: as last synced). */
    public boolean needsUltra() {
        if (level != null && level.isClientSide)
            return needsUltraClient;
        return currentRecipe != null && currentRecipe.ultra();
    }

    /** The heat the current recipe needs while the chamber turns; nothing for an Ultra recipe (no exchanger gives it). */
    @Override
    public HeatCondition heatDemand() {
        if (currentRecipe == null || stalled || currentRecipe.ultra() || workingSpeed() < layout.minRpm())
            return HeatCondition.NONE;
        return currentRecipe.heat();
    }

    // ---- Processing ---------------------------------------------------------------------------------------------

    @Override
    public void tick() {
        if (level != null && !level.isClientSide) {
            if (heatScanRequested) {
                heatScanRequested = false;
                scanHeat();
            }
            // A finished cycle that was waiting for room (or heat) must not complete while the heat is missing.
            if (!heatOk())
                progress = Math.min(progress, processingTime(currentRecipe) - 1);
        }
        super.tick();
    }

    /** Normal speed while the heat is enough, nothing without it. */
    @Override
    protected float speedMultiplier() {
        return heatOk() ? super.speedMultiplier() : 0;
    }

    @Override
    protected int processingTime(CrystalGrowingRecipe recipe) {
        return recipe.time();
    }

    @Override
    public State state() {
        State state = super.state();
        if (state == State.RUNNING && level != null && !level.isClientSide && !heatOk())
            return State.NEEDS_HEAT;
        return state;
    }

    @Override
    protected MutableComponent needsHeatText() {
        return Component.translatable(needsUltra() ? "createevenmorerecipes.growth_chamber.needs_ultra"
            : "createevenmorerecipes.growth_chamber.needs_heat");
    }

    @Override
    protected void onRunsCompleted(CrystalGrowingRecipe recipe, int runs) {
        if (level != null)
            machineSound(SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.8f,
                0.9f + level.random.nextFloat() * 0.3f);
    }

    // ---- Client -------------------------------------------------------------------------------------------------

    /** Steps the animation values and lets a glint rise off the seed while it grows. */
    @Override
    protected void clientTick() {
        fluidLevel.tickChaser();
        growth.tickChaser();
        if (clientState() != State.RUNNING || level == null || level.random.nextInt(8) != 0)
            return;
        double x = worldPosition.getX() + 0.5 + (level.random.nextDouble() - 0.5) * 0.3;
        double z = worldPosition.getZ() + 0.5 + (level.random.nextDouble() - 0.5) * 0.3;
        level.addParticle(ParticleTypes.END_ROD, x, worldPosition.getY() + 0.55, z, 0, 0.02, 0);
    }

    // ---- Block entity plumbing ----------------------------------------------------------------------------------

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.putInt("HeatLevel", heat.level().ordinal());
        compound.putBoolean("HeatUltra", heat.ultra());
        if (clientPacket)
            compound.putBoolean("NeedsUltra", currentRecipe != null && currentRecipe.ultra());
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        HeatLevel[] levels = HeatLevel.values();
        heat = new AutoclaveHeat(levels[Math.max(0, Math.min(levels.length - 1, compound.getInt("HeatLevel")))],
            compound.getBoolean("HeatUltra"));
        heatScanRequested = true;
        super.read(compound, registries, clientPacket);
        if (clientPacket) {
            needsUltraClient = compound.getBoolean("NeedsUltra");
            float fluidTarget = inputTank == null ? 0 : inputTank.getFluidAmount() / (float) inputTank.getCapacity();
            float growthTarget = progressPercent() / 100f;
            if (animInit) {
                fluidLevel.chase(fluidTarget, 0.3, Chaser.EXP);
                growth.chase(growthTarget, 0.25, Chaser.EXP);
            } else {
                fluidLevel.startWithValue(fluidTarget);
                growth.startWithValue(growthTarget);
            }
            animInit = true;
        }
    }

    /** Goggles: the base's name, state, tank and stress, then the heat under the chamber. */
    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        boolean enough = !(state() == State.NEEDS_HEAT);
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.crucible.heat",
            Component.translatable("createevenmorerecipes.crucible.heat." + heat.key())))
            .withStyle(enough ? ChatFormatting.GOLD : ChatFormatting.RED));
        return true;
    }
}
