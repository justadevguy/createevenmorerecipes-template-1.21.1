package com.more_recipes.even_more_recipes.supply.control;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class SchedulerBlock extends RulesBlock implements IBE<SchedulerBlockEntity> {

    public static final MapCodec<SchedulerBlock> CODEC = simpleCodec(SchedulerBlock::new);

    public SchedulerBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos,
                                   boolean moving) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof SchedulerBlockEntity be)
            be.redstone(level.hasNeighborSignal(pos));
    }

    @Override
    public Class<SchedulerBlockEntity> getBlockEntityClass() {
        return SchedulerBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends SchedulerBlockEntity> getBlockEntityType() {
        return ControlCentre.ORDER_SCHEDULER_BE.get();
    }
}
