package com.more_recipes.even_more_recipes.travel;

import com.more_recipes.even_more_recipes.trolley.RailPartBlock;
import com.more_recipes.even_more_recipes.trolley.RailPartBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A rail junction for riders: a free ride ends its path here and carries on down the branch the rider looks at. */
public class RiderSwitchBlock extends RailPartBlock<RailPartBlockEntity> {

    private static final VoxelShape CORE = Block.box(4, 4, 4, 12, 12, 12);

    public RiderSwitchBlock(Properties properties) {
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
    public Class<RailPartBlockEntity> getBlockEntityClass() {
        return RailPartBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends RailPartBlockEntity> getBlockEntityType() {
        return Travel.SWITCH_BE.get();
    }
}
