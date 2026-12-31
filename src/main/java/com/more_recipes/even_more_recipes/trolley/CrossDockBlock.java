package com.more_recipes.even_more_recipes.trolley;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;

/** The Cross-dock: a rail part that splits mixed cargo by address into empty trolleys. */
public class CrossDockBlock extends RailPartBlock<CrossDockBlockEntity> {

    private static final VoxelShape CORE = Block.box(2, 2, 2, 14, 14, 14);

    public CrossDockBlock(Properties properties) {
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

    /** Comparator: 7 with a trolley to split, 15 while splitting. */
    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return getBlockEntityOptional(level, pos).map(CrossDockBlockEntity::comparatorOutput).orElse(0);
    }

    @Override
    public Class<CrossDockBlockEntity> getBlockEntityClass() {
        return CrossDockBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends CrossDockBlockEntity> getBlockEntityType() {
        return Trolleys.CROSS_DOCK_BE.get();
    }
}
