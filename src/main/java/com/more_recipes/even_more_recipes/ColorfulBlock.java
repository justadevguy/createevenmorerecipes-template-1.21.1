package com.more_recipes.even_more_recipes;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class ColorfulBlock extends Block {
    // Matches the Blockbench model: from [0,0,0] to [16,12,16]
    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 12, 16);

    public ColorfulBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }
}