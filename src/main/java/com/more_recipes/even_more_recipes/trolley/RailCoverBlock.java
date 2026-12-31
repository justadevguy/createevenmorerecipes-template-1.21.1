package com.more_recipes.even_more_recipes.trolley;

import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The Rail Cover: a rail part in a casing (a 10 pixel box with thick sleeves) that joins every neighbouring rail part like
 * an Overhead Rail does. It is cosmetic: it carries every trolley and caps neither the speed nor the trolleys of the line
 * (like a switch), so it can sit in a line of any tier. Decor for the stretch of a line that should look enclosed.
 */
public class RailCoverBlock extends RailPartBlock<RailPartBlockEntity> {

    private static final VoxelShape CORE = Block.box(3, 3, 3, 13, 13, 13);

    public RailCoverBlock(Properties properties) {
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
    protected int armMin() {
        return 3;
    }

    @Override
    public Class<RailPartBlockEntity> getBlockEntityClass() {
        return RailPartBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends RailPartBlockEntity> getBlockEntityType() {
        return Trolleys.COVER_BE.get();
    }
}
