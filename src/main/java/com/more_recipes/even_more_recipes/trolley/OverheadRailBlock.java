package com.more_recipes.even_more_recipes.trolley;

import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The Overhead Rail: a 4 pixel beam that joins every neighbouring rail part, so one block is a straight, a bend, a
 * T, a crossing or a vertical riser depending on what is next to it (up and down count). Trolleys hang below it.
 */
public class OverheadRailBlock extends RailPartBlock<RailPartBlockEntity> {

    private static final VoxelShape CORE = Block.box(5, 5, 5, 11, 11, 11);

    private final RailTier tier;

    public OverheadRailBlock(Properties properties, RailTier tier) {
        super(properties);
        this.tier = tier;
    }

    @Override
    public RailTier railTier() {
        return tier;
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
        return Trolleys.RAIL_BE.get();
    }
}
