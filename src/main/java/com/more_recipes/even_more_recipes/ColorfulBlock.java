package com.more_recipes.even_more_recipes;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class ColorfulBlock extends Block {
    // Each Block.box(...) uses the same numbers as a cube's "from" and "to" in Blockbench:
    // Block.box(fromX, fromY, fromZ, toX, toY, toZ), in pixels (0-16).
    private static final VoxelShape BASE    = Block.box(0, 0, 0, 16, 11, 16);
    private static final VoxelShape LIGHT_1 = Block.box(0, 11, 0, 4, 15, 4);    // north-west corner
    private static final VoxelShape LIGHT_2 = Block.box(12, 11, 0, 16, 15, 4);  // north-east corner
    private static final VoxelShape LIGHT_3 = Block.box(12, 11, 12, 16, 15, 16); // south-east corner
    private static final VoxelShape LIGHT_4 = Block.box(0, 11, 12, 4, 15, 16);  // south-west corner

    // Shapes.or(...) glues the boxes together into one hitbox.
    private static final VoxelShape SHAPE = Shapes.or(BASE, LIGHT_1, LIGHT_2, LIGHT_3, LIGHT_4);

    public ColorfulBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }
}