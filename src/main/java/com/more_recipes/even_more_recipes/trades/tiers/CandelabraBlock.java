package com.more_recipes.even_more_recipes.trades.tiers;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A standing three-candle candelabra (light 12, small shape): trades chat 11 decor. */
public class CandelabraBlock extends Block {

    private static final VoxelShape SHAPE = Block.box(3, 0, 6, 13, 14, 10);

    public CandelabraBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }
}
