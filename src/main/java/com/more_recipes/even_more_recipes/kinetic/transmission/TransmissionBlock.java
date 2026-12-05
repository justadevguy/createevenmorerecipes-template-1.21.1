package com.more_recipes.even_more_recipes.kinetic.transmission;

import com.simibubi.create.content.kinetics.RotationPropagator;
import com.simibubi.create.content.kinetics.base.AbstractEncasedShaftBlock;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.ticks.TickPriority;

/**
 * Base of the Kinetic tier's inline transmission blocks (Ratio Gearbox, Kinetic Governor, Overload Breaker): a steel
 * casing along one {@code AXIS} whose block entity is a {@code SplitShaftBlockEntity}, like Create's Gearshift and
 * Clutch. The speed of the face away from the source is the block entity's rotation speed modifier; whenever that
 * changes, the block re-propagates the way the Gearshift does.
 */
public abstract class TransmissionBlock extends AbstractEncasedShaftBlock implements IBE<TransmissionBlockEntity> {

    protected TransmissionBlock(Properties properties) {
        super(properties);
    }

    @Override
    public Class<TransmissionBlockEntity> getBlockEntityClass() {
        return TransmissionBlockEntity.class;
    }

    /**
     * Cuts the network behind this block off its source (so the downstream side forgets its old speed) and, if asked,
     * adds it back on the next tick, when the block entity's modifier has its new value. Call this after changing
     * whatever the modifier depends on.
     */
    public void detachKinetics(Level level, BlockPos pos, boolean reAttachNextTick) {
        if (level.isClientSide)
            return;
        BlockEntity be = level.getBlockEntity(pos);
        if (!(be instanceof KineticBlockEntity kinetic))
            return;
        RotationPropagator.handleRemoved(level, pos, kinetic);
        if (reAttachNextTick)
            level.scheduleTick(pos, this, 1, TickPriority.EXTREMELY_HIGH);
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (level.getBlockEntity(pos) instanceof KineticBlockEntity kinetic)
            RotationPropagator.handleAdded(level, pos, kinetic);
    }
}
