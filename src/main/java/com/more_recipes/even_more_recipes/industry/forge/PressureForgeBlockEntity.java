package com.more_recipes.even_more_recipes.industry.forge;

import java.util.List;

import com.more_recipes.even_more_recipes.ore_processing.autoclave.AutoclaveHeat;
import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Pressure Forge: a kinetic forge, turned by a shaft on top, that only works on <b>Ultra</b> heat (an Ultra Extreme
 * Blaze Burner directly below). Two input slots and a 9 slot output buffer; every recipe is a {@code pressure_forging}
 * recipe and needs that heat.
 * <p>
 * It sits on the Workshop machine base. The heat under it is read on lazy ticks and neighbour changes
 * ({@link AutoclaveHeat}, as the Autoclave and the Crucible do). Without Ultra heat the machine is in
 * {@link State#NEEDS_HEAT}: it makes no progress and consumes nothing (a cycle that was waiting to finish waits). Progress per
 * tick is |RPM| / 64, so {@code processing_time} is in ticks at 64 RPM.
 */
public class PressureForgeBlockEntity extends WorkshopMachineBlockEntity<ForgingRecipe> {

    /** Stress per RPM. */
    public static final double STRESS_IMPACT = 16;
    public static final MachineLayout LAYOUT = MachineLayout.items(2, 9);
    /** {@code processing_time} is in ticks at this speed. */
    public static final float FORGE_RPM = 64;
    private static final int DEFAULT_FORGE_TIME = 200;

    private AutoclaveHeat heat = AutoclaveHeat.NONE;
    private boolean heatScanRequested = true;

    public PressureForgeBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, false, LAYOUT);
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return PressureForges.PRESSURE_FORGING;
    }

    // ---- Heat ---------------------------------------------------------------------------------------------------

    /** The heat under the forge as last scanned (synced to the client). */
    public AutoclaveHeat heat() {
        return heat;
    }

    /** Asks for a new look at the burner below (a neighbour changed). Done on the next tick. */
    public void requestHeatScan() {
        heatScanRequested = true;
    }

    @Override
    public void lazyTick() {
        super.lazyTick();
        heatScanRequested = true;
    }

    private void scanHeat() {
        AutoclaveHeat found = AutoclaveHeat.of(level.getBlockState(worldPosition.below()));
        if (found.equals(heat))
            return;
        heat = found;
        markDirty();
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
            if (!heat.ultra() && currentRecipe != null)
                progress = Math.min(progress, processingTime(currentRecipe) - 1);
        }
        super.tick();
    }

    /** |RPM| / 64 on Ultra heat, nothing without it. */
    @Override
    protected float speedMultiplier() {
        return heat.ultra() ? REFERENCE_RPM / FORGE_RPM : 0;
    }

    @Override
    protected int processingTime(ForgingRecipe recipe) {
        int time = recipe.getProcessingDuration();
        return time > 0 ? time : DEFAULT_FORGE_TIME;
    }

    @Override
    public State state() {
        State state = super.state();
        if (state == State.RUNNING && level != null && !level.isClientSide && !heat.ultra())
            return State.NEEDS_HEAT;
        return state;
    }

    @Override
    protected void onRunsCompleted(ForgingRecipe recipe, int runs) {
        if (level != null)
            level.playSound(null, worldPosition, SoundEvents.ANVIL_PLACE, SoundSource.BLOCKS, 0.4f,
                0.7f + level.random.nextFloat() * 0.2f);
    }

    // ---- Client -------------------------------------------------------------------------------------------------

    /** Sparks and embers thrown off the anvil while it runs. */
    @Override
    protected void clientTick() {
        if (clientState() != State.RUNNING || level == null)
            return;
        RandomSource random = level.random;
        if (random.nextInt(2) != 0)
            return;
        double angle = random.nextDouble() * Math.PI * 2;
        double x = worldPosition.getX() + 0.5 + Math.cos(angle) * 0.2;
        double z = worldPosition.getZ() + 0.5 + Math.sin(angle) * 0.2;
        double y = worldPosition.getY() + 0.4;
        level.addParticle(ParticleTypes.ELECTRIC_SPARK, x, y, z, Math.cos(angle) * 0.1, 0.06 + random.nextDouble() * 0.06,
            Math.sin(angle) * 0.1);
        if (random.nextInt(3) == 0)
            level.addParticle(ParticleTypes.LAVA, x, y, z, 0, 0, 0);
        if (random.nextInt(6) == 0)
            level.addParticle(ParticleTypes.FLAME, x, y, z, Math.cos(angle) * 0.03, 0.04, Math.sin(angle) * 0.03);
    }

    // ---- Block entity plumbing ----------------------------------------------------------------------------------

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.putInt("HeatLevel", heat.level().ordinal());
        compound.putBoolean("HeatUltra", heat.ultra());
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        HeatLevel[] levels = HeatLevel.values();
        heat = new AutoclaveHeat(levels[Math.max(0, Math.min(levels.length - 1, compound.getInt("HeatLevel")))],
            compound.getBoolean("HeatUltra"));
        heatScanRequested = true;
        super.read(compound, registries, clientPacket);
    }

    /** Goggles: the base's name, state and stress, then the heat under the forge. */
    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.crucible.heat",
            Component.translatable("createevenmorerecipes.crucible.heat." + heat.key())))
            .withStyle(heat.ultra() ? ChatFormatting.LIGHT_PURPLE : ChatFormatting.GRAY));
        return true;
    }
}
