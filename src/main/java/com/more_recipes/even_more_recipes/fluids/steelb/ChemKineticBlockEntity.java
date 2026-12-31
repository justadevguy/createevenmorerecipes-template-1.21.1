package com.more_recipes.even_more_recipes.fluids.steelb;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import com.more_recipes.even_more_recipes.compressed_kinetics.CompressionTier;
import com.more_recipes.even_more_recipes.industry.exchanger.HeatDemander;
import com.more_recipes.even_more_recipes.ore_processing.autoclave.AutoclaveHeat;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.foundation.item.ItemHelper;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A kinetic chemistry machine (Hydrotreater, Polymerizer): turned by a shaft on its top face, heated from below
 * ({@link AutoclaveHeat}, looked at on lazy ticks and neighbour changes). Progress per tick is
 * {@code |RPM| / 64 * speedFactor * rateFactor()}, so a recipe's {@code processing_time} is in ticks at 64 RPM.
 */
public abstract class ChemKineticBlockEntity extends KineticBlockEntity implements ChemMachine, HeatDemander {

    /** RPM at which a recipe takes exactly its {@code processing_time}. */
    public static final float BASE_RPM = 64f;

    protected final ChemCore core;
    private final float speedFactor;
    private AutoclaveHeat heat = AutoclaveHeat.NONE;
    private boolean heatScanRequested = true;
    private boolean dirty;

    protected ChemKineticBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, ChemRecipe.Kind kind,
                                     ChemCore.Layout layout, float speedFactor) {
        super(type, pos, state);
        this.speedFactor = speedFactor;
        this.core = new ChemCore(kind, layout, this::markDirty).owner(this);
        setLazyTickRate(10);
    }

    @Override
    public ChemCore core() {
        return core;
    }

    /** Compressed or Supercompressed (by the block), NONE for the plain machine. */
    public CompressionTier compressionTier() {
        return WorkshopMachines.tierOf(CompressedMachine.isCompressed(this), getBlockState());
    }

    /** Extra speed factor of the machine right now (a Cold Plate boost); 1 normally. */
    protected float rateFactor() {
        return 1f;
    }

    public AutoclaveHeat heat() {
        return heat;
    }

    public void requestHeatScan() {
        heatScanRequested = true;
    }

    @Override
    public HeatCondition heatDemand() {
        return core.heatDemand();
    }

    private void markDirty() {
        dirty = true;
        setChanged();
    }

    @Override
    public void setLevel(Level level) {
        super.setLevel(level);
        core.bind(level);
    }

    @Override
    public void lazyTick() {
        super.lazyTick();
        heatScanRequested = true;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null)
            return;
        if (level.isClientSide) {
            if (core.isRunning() && level.getGameTime() % 8 == 0)
                level.addParticle(ParticleTypes.SMOKE, worldPosition.getX() + 0.25 + level.random.nextDouble() * 0.5,
                    worldPosition.getY() + 1.05, worldPosition.getZ() + 0.25 + level.random.nextDouble() * 0.5, 0, 0.03, 0);
            return;
        }
        if (heatScanRequested) {
            heatScanRequested = false;
            AutoclaveHeat found = AutoclaveHeat.of(level.getBlockState(worldPosition.below()));
            if (!found.equals(heat)) {
                heat = found;
                core.recheck();
                markDirty();
            }
        }
        float rate = Math.abs(getSpeed()) / BASE_RPM * speedFactor * rateFactor() * com.more_recipes.even_more_recipes.maintenance.MachineBuffs.speedFactor(this);
        core.tick(level, rate, heat, 1, forcedState());
        if (dirty && level.getGameTime() % 5 == 0) {
            dirty = false;
            sendData();
        }
    }

    @Override
    public void invalidate() {
        super.invalidate();
        invalidateCapabilities();
    }

    @Override
    public void destroy() {
        super.destroy();
        ItemHelper.dropContents(level, worldPosition, core.outputInv);
        ItemHelper.dropContents(level, worldPosition, core.catalystInv);
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        core.write(compound, registries);
        compound.putInt("HeatLevel", heat.level().ordinal());
        compound.putBoolean("HeatUltra", heat.ultra());
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        core.read(compound, registries);
        HeatLevel[] levels = HeatLevel.values();
        heat = new AutoclaveHeat(levels[Math.max(0, Math.min(levels.length - 1, compound.getInt("HeatLevel")))],
            compound.getBoolean("HeatUltra"));
        heatScanRequested = true;
        super.read(compound, registries, clientPacket);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        compressionTier().addGoggleLine(tooltip);
        core.goggles(tooltip);
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.chem.heat",
            Component.translatable("createevenmorerecipes.chem.heat." + heat.key()))));
        containedFluidTooltip(tooltip, isPlayerSneaking, core.fluidHandler);
        return true;
    }

    /** Subclasses that want to show more goggles lines call this; kept for symmetry with {@link ChemMachineBlockEntity}. */
    protected @Nullable ChemCore.State forcedState() {
        return null;
    }
}
