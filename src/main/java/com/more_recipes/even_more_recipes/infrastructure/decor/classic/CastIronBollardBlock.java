package com.more_recipes.even_more_recipes.infrastructure.decor.classic;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A 6x14x6 px post that blocks movement like a fence (collision 1.5 blocks tall). */
public class CastIronBollardBlock extends Block {

    private static final VoxelShape SHAPE = Block.box(5, 0, 5, 11, 14, 11);
    private static final VoxelShape COLLISION = Block.box(5, 0, 5, 11, 24, 11);

    public CastIronBollardBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return COLLISION;
    }
}
