package com.more_recipes.even_more_recipes.travel.walk;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Keeps the block's {@link Flow} state in step with its rotation. */
public class FlowBlockEntity extends KineticBlockEntity {

    public FlowBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || !getBlockState().hasProperty(Flow.PROPERTY))
            return;
        Flow flow = Flow.of(isOverStressed() ? 0 : getSpeed());
        if (getBlockState().getValue(Flow.PROPERTY) != flow)
            switchToBlockState(level, worldPosition, getBlockState().setValue(Flow.PROPERTY, flow));
    }
}
