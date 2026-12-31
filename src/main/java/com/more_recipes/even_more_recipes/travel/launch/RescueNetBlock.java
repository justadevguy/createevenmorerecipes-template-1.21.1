package com.more_recipes.even_more_recipes.travel.launch;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Catches any fall without damage and without a bounce. */
public class RescueNetBlock extends Block {

    // Over 0.2 high, or the game treats the block below as the one landed on.
    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 5, 16);

    public RescueNetBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, float fallDistance) {}
}
