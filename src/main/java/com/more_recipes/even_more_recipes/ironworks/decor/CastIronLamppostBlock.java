package com.more_recipes.even_more_recipes.ironworks.decor;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Cast Iron Lamppost: industrial streetlamp emitting light level 14.
 */
public class CastIronLamppostBlock extends Block {

    private static final VoxelShape SHAPE = Shapes.or(
        Block.box(5, 0, 5, 11, 2, 11),
        Block.box(6.5, 2, 6.5, 9.5, 12, 9.5),
        Block.box(4, 12, 4, 12, 16, 12)
    );

    public CastIronLamppostBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }
}
