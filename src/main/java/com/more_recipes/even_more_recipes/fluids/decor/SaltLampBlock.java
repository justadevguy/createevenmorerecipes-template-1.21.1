package com.more_recipes.even_more_recipes.fluids.decor;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A salt crystal on a small base: light 12, 8 x 12 x 8 pixels. */
public class SaltLampBlock extends Block {
    private static final VoxelShape SHAPE = Block.box(4, 0, 4, 12, 12, 12);

    public SaltLampBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }
}
