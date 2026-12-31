package com.more_recipes.even_more_recipes.trolley;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The Transshipment Dock: a rail terminal that holds two trolleys side by side and moves cargo from the loaded one (the
 * source) into the other (the target), e.g. from a Frontier trolley into a Compressed one. Comparator: 7 with one
 * trolley, 15 with two.
 */
public class TransshipmentDockBlock extends RailPartBlock<TransshipmentDockBlockEntity> {

    private static final VoxelShape CORE = Block.box(2, 2, 2, 14, 14, 14);

    public TransshipmentDockBlock(Properties properties) {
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

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return getBlockEntityOptional(level, pos).map(TransshipmentDockBlockEntity::comparatorOutput).orElse(0);
    }

    @Override
    public Class<TransshipmentDockBlockEntity> getBlockEntityClass() {
        return TransshipmentDockBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends TransshipmentDockBlockEntity> getBlockEntityType() {
        return Trolleys.DOCK_BE.get();
    }
}
