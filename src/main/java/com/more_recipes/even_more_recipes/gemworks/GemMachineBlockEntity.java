package com.more_recipes.even_more_recipes.gemworks;

import java.util.List;

import com.more_recipes.even_more_recipes.industry.exchanger.HeatDemander;
import com.more_recipes.even_more_recipes.ore_processing.autoclave.AutoclaveHeat;
import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.createmod.catnip.animation.LerpedFloat;
import net.createmod.catnip.animation.LerpedFloat.Chaser;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Gemworks lab machines (HPHT Press, CVD Reactor) on the Workshop machine base: turned by a shaft on the TOP (the
 * heater it reads sits directly below), a recipe that needs more heat than is there consumes nothing and waits
 * ({@link State#NEEDS_HEAT}); {@code "ultra"} recipes need an Ultra-heated Extreme Blaze Burner or Oxy-Hydrogen
 * Burner. Same heat handling as the Crystal Growth Chamber. A {@link HeatDemander}: a Lava Heater or Coke Firebox
 * burns only while the machine has work. Machine Upgrades, Tuning Crystals and Lubrication apply through the base.
 * {@code processing_time} is in ticks at 16 RPM. The two machines are thin subclasses that pass their recipe type,
 * layout, sound and particle.
 */
public abstract class GemMachineBlockEntity<R extends GemRecipe> extends WorkshopMachineBlockEntity<R> implements HeatDemander {

    private final WorkshopRecipeType recipeType;
    private final SoundEvent doneSound;
    private final ParticleOptions particle;

    // Fields assigned after super(): Create's constructor runs addBehaviours first.
    private AutoclaveHeat heat = AutoclaveHeat.NONE;
    private boolean heatScanRequested = true;
    private boolean needsUltraClient;
    private boolean animInit;
    /** Client animation: the tank fill (0 to 1) and the run's progress (0 to 1). */
    public final LerpedFloat fluidLevel = LerpedFloat.linear().startWithValue(0);
    public final LerpedFloat growth = LerpedFloat.linear().startWithValue(0);

    protected GemMachineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, WorkshopRecipeType recipeType,
                                    MachineLayout layout, SoundEvent doneSound, ParticleOptions particle) {
        super(type, pos, state, false, layout);
        this.recipeType = recipeType;
        this.doneSound = doneSound;
        this.particle = particle;
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return recipeType;
    }

    // ---- Heat ---------------------------------------------------------------------------------------------------

    /** The heat under the machine as last scanned (synced to the client). */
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

    /** True if there is no recipe yet, or the heat under the machine is enough for it. */
    private boolean heatOk() {
        return currentRecipe == null || currentRecipe.heatSatisfied(heat);
    }

    /** True if the recipe the machine is waiting on needs Ultra heat (server: live; client: as last synced). */
    public boolean needsUltra() {
        if (level != null && level.isClientSide)
            return needsUltraClient;
        return currentRecipe != null && currentRecipe.ultra();
    }

    /** The heat the current recipe needs while the machine turns; nothing for an Ultra recipe (no exchanger gives it). */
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
    protected int processingTime(R recipe) {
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
        return Component.translatable(needsUltra() ? "createevenmorerecipes.gemworks.needs_ultra"
            : "createevenmorerecipes.gemworks.needs_heat");
    }

    @Override
    protected void onRunsCompleted(R recipe, int runs) {
        if (level != null)
            machineSound(doneSound, SoundSource.BLOCKS, 0.8f, 0.9f + level.random.nextFloat() * 0.3f);
    }

    // ---- Client -------------------------------------------------------------------------------------------------

    /** Steps the animation values and lets a particle rise off the work while it runs. */
    @Override
    protected void clientTick() {
        fluidLevel.tickChaser();
        growth.tickChaser();
        if (clientState() != State.RUNNING || level == null || level.random.nextInt(8) != 0)
            return;
        double x = worldPosition.getX() + 0.5 + (level.random.nextDouble() - 0.5) * 0.3;
        double z = worldPosition.getZ() + 0.5 + (level.random.nextDouble() - 0.5) * 0.3;
        level.addParticle(particle, x, worldPosition.getY() + 0.9, z, 0, 0.02, 0);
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

    /** Goggles: the base's name, state, tank and stress, then the heat under the machine. */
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
