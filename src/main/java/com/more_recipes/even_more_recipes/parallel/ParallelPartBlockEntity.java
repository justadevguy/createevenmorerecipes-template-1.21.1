package com.more_recipes.even_more_recipes.parallel;

import java.util.List;

import javax.annotation.Nullable;

import com.more_recipes.even_more_recipes.lubrication.LubricationProxy;
import com.simibubi.create.content.kinetics.belt.behaviour.BeltProcessingBehaviour;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BehaviourType;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Stands in for the master at a side lane. A belt or depot below asks the block two above it for a
 * {@link BeltProcessingBehaviour}; this returns the master's, so the master presses / deploys onto all three lanes.
 * Only that behaviour is forwarded, so filters, value boxes and the like stay on the master.
 * A basin below finds the master through {@code BasinBlockEntityMixin}.
 */
public class ParallelPartBlockEntity extends SmartBlockEntity implements LubricationProxy {

    public ParallelPartBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    /** An oiler or grease on a side part lubricates the master that does the work. */
    @Override
    public @Nullable BlockEntity lubricationTarget() {
        return master();
    }

    @Nullable
    public BlockEntity master() {
        if (level == null)
            return null;
        return level.getBlockEntity(ParallelPartBlock.masterPos(getBlockState(), worldPosition));
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends BlockEntityBehaviour> T getBehaviour(BehaviourType<T> type) {
        if (type == BeltProcessingBehaviour.TYPE && master() instanceof SmartBlockEntity master)
            return master.getBehaviour(type);
        return super.getBehaviour(type);
    }
}
