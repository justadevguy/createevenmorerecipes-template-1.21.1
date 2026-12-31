package com.more_recipes.even_more_recipes.trolley;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The Waypoint Post: a rail part a Route Card can name as a stop to force a route through one branch of a junction. A
 * trolley whose next stop it is goes through without stopping (it is taken in and sent on at once); every other trolley
 * passes it like any rail part.
 */
public class WaypointPostBlock extends RailPartBlock<WaypointPostBlockEntity> {

    private static final VoxelShape CORE = Block.box(3, 3, 3, 13, 13, 13);

    public WaypointPostBlock(Properties properties) {
        super(properties);
    }

    @Override
    public net.minecraft.world.level.block.state.BlockState getStateForPlacement(BlockPlaceContext context) {
        return withConnections(defaultBlockState(), context.getLevel(), context.getClickedPos());
    }

    @Override
    protected VoxelShape coreShape(BlockState state) {
        return CORE;
    }

    @Override
    public Class<WaypointPostBlockEntity> getBlockEntityClass() {
        return WaypointPostBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends WaypointPostBlockEntity> getBlockEntityType() {
        return Trolleys.WAYPOINT_BE.get();
    }
}
