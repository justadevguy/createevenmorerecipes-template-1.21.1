package com.more_recipes.even_more_recipes.fluids.steelb;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import com.more_recipes.even_more_recipes.compressed_kinetics.CompressionTier;
import com.more_recipes.even_more_recipes.industry.exchanger.HeatDemander;
import com.more_recipes.even_more_recipes.ore_processing.autoclave.AutoclaveHeat;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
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
 * A non-kinetic chemistry machine (Steam Cracker, Prilling Tower): one run per recipe time at progress 1 per tick,
 * optionally heated from below. Subclasses hook the Prilling Tower's height ({@link #itemScale()},
 * {@link #forcedState()}).
 */
public abstract class ChemMachineBlockEntity extends SmartBlockEntity implements ChemMachine, HeatDemander, IHaveGoggleInformation {

    protected final ChemCore core;
    private final boolean heated;
    private AutoclaveHeat heat = AutoclaveHeat.NONE;
    private boolean heatScanRequested = true;
    private boolean dirty;

    protected ChemMachineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, ChemRecipe.Kind kind,
                                     ChemCore.Layout layout, boolean heated) {
        super(type, pos, state);
        this.heated = heated;
        this.core = new ChemCore(kind, layout, this::markDirty).owner(this);
        setLazyTickRate(10);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    @Override
    public ChemCore core() {
        return core;
    }

    /** Compressed or Supercompressed (by the block), NONE for the plain machine. */
    public CompressionTier compressionTier() {
        return WorkshopMachines.tierOf(CompressedMachine.isCompressed(this), getBlockState());
    }

    /** Progress per tick (1 = the recipe time in ticks); a Compressed machine runs faster. */
    protected float rate() {
        return 1f;
    }

    /** Multiplier of the item results of one run (the Prilling Tower's height). */
    protected int itemScale() {
        return 1;
    }

    /** A state that stops the machine (the tower has no segment yet), or null. */
    protected @Nullable ChemCore.State forcedState() {
        return null;
    }

    /** Extra goggles lines. */
    protected void goggleExtras(List<Component> tooltip) {}

    /** The block's neighbour changed: look at the heat (and for a tower, the segments) again. */
    public void requestScan() {
        heatScanRequested = true;
    }

    @Override
    public HeatCondition heatDemand() {
        return heated ? core.heatDemand() : HeatCondition.NONE;
    }

    public AutoclaveHeat heat() {
        return heat;
    }

    protected void markDirty() {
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
        requestScan();
    }

    /** Server tick work other than the cycle (a tower scan). */
    protected void serverScan() {}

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
            serverScan();
            if (heated) {
                AutoclaveHeat found = AutoclaveHeat.of(level.getBlockState(worldPosition.below()));
                if (!found.equals(heat)) {
                    heat = found;
                    core.recheck();
                    markDirty();
                }
            }
        }
        core.tick(level, rate() * com.more_recipes.even_more_recipes.maintenance.MachineBuffs.speedFactor(this), heat, itemScale(), forcedState());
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
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        compressionTier().addGoggleLine(tooltip);
        core.goggles(tooltip);
        if (heated)
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.chem.heat",
                Component.translatable("createevenmorerecipes.chem.heat." + heat.key()))));
        goggleExtras(tooltip);
        com.more_recipes.even_more_recipes.maintenance.MachineBuffs.addGoggleLines(this, tooltip); // Maintenance buffs
        containedFluidTooltip(tooltip, isPlayerSneaking, core.fluidHandler);
        return true;
    }
}
