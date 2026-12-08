package com.more_recipes.even_more_recipes.quartz.growth;

import javax.annotation.Nullable;

import dev.engine_room.flywheel.lib.visualization.VisualizationHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Block entity of the Parallel Crystal Growth Chamber, for the master AND the two {@link GrowthLaneBlock} lanes: each
 * is a full {@link GrowthChamberBlockEntity} (own seed slot, outputs, tank, heater reading and recipe). A lane's speed
 * is its master's, and only the master is on the kinetic network, so it registers the whole row's stress.
 */
public class ParallelGrowthChamberBlockEntity extends GrowthChamberBlockEntity {

    private float shownSpeed;

    public ParallelGrowthChamberBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, false);
    }

    // ---- Lanes ----------------------------------------------------------------------------------------------------

    private boolean isLane() {
        return getBlockState().getBlock() instanceof GrowthLaneBlock;
    }

    /** The master's block entity (this one for the master), or null while it isn't there. */
    private @Nullable ParallelGrowthChamberBlockEntity master() {
        if (!isLane())
            return this;
        return level != null && level.getBlockEntity(GrowthLaneBlock.masterPos(getBlockState(), worldPosition))
            instanceof ParallelGrowthChamberBlockEntity m ? m : null;
    }

    // ---- Stress ---------------------------------------------------------------------------------------------------

    /**
     * Only the master is on the kinetic network and it registers all of the row's stress, so each lane contributes a
     * third of it, scaled by that lane's own upgrades: registered / 3 x (sum of the three lanes' stress factors).
     */
    @Override
    public float calculateStressApplied() {
        float own = super.calculateStressApplied();
        if (isLane() || level == null)
            return own;
        float registered = own / upgrades.stressFactor();
        float factors = upgrades.stressFactor();
        Direction.Axis axis = getBlockState().getValue(ParallelGrowthChamberBlock.ROW);
        for (int side : new int[] {-1, 1}) {
            float factor = level.getBlockEntity(worldPosition.relative(axis, side)) instanceof ParallelGrowthChamberBlockEntity lane
                && lane.isLane() ? lane.upgrades.stressFactor() : 1;
            factors += factor;
        }
        float impact = registered / ParallelGrowthChamberBlock.LANES * factors;
        this.lastStressApplied = impact;
        return impact;
    }

    /** Lets the network count the stress again (server, master only). */
    private void pushStress() {
        if (level != null && !level.isClientSide && hasNetwork())
            getOrCreateNetwork().updateStressFor(this, calculateStressApplied());
    }

    /** A lane's upgrades changed: its master recomputes the row's stress. */
    @Override
    public void onUpgradesChanged() {
        super.onUpgradesChanged();
        if (isLane()) {
            ParallelGrowthChamberBlockEntity master = master();
            if (master != null && master != this)
                master.pushStress();
        }
    }

    /** A lane that loaded with upgrades tells its master once, as the master may have counted before it was there. */
    @Override
    public void initialize() {
        super.initialize();
        if (isLane() && !upgrades.isEmpty()) {
            ParallelGrowthChamberBlockEntity master = master();
            if (master != null && master != this)
                master.pushStress();
        }
    }

    /** A lane turns at its master's speed. */
    @Override
    public float getSpeed() {
        if (!isLane())
            return super.getSpeed();
        ParallelGrowthChamberBlockEntity master = master();
        return master == null ? 0 : master.getSpeed();
    }

    @Override
    public float getTheoreticalSpeed() {
        if (!isLane())
            return super.getTheoreticalSpeed();
        ParallelGrowthChamberBlockEntity master = master();
        return master == null ? 0 : master.getTheoreticalSpeed();
    }

    /** A lane's visual doesn't hear about the master's speed changes, so it is told. */
    @Override
    protected void clientTick() {
        super.clientTick();
        if (isLane()) {
            float speed = getSpeed();
            if (speed != shownSpeed) {
                shownSpeed = speed;
                VisualizationHelper.queueUpdate(this);
            }
        }
    }
}
