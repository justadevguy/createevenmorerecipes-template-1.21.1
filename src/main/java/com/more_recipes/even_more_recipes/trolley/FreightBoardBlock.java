package com.more_recipes.even_more_recipes.trolley;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;

/** The Freight Board: a rail part that lists the open orders of its whole line. */
public class FreightBoardBlock extends RailPartBlock<FreightBoardBlockEntity> {

    private static final VoxelShape CORE = Block.box(3, 3, 3, 13, 13, 13);

    public FreightBoardBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return withConnections(defaultBlockState(), context.getLevel(), context.getClickedPos());
    }

    @Override
    protected VoxelShape coreShape(BlockState state) {
        return CORE;
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    /** Comparator: open order lines (capped at 15). */
    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return getBlockEntityOptional(level, pos).map(b -> Math.min(15, b.open())).orElse(0);
    }

    @Override
    public Class<FreightBoardBlockEntity> getBlockEntityClass() {
        return FreightBoardBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends FreightBoardBlockEntity> getBlockEntityType() {
        return Trolleys.BOARD_BE.get();
    }
}
