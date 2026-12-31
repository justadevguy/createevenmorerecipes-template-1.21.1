package com.more_recipes.even_more_recipes.fluids.drilling;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A lattice section of the drilling derrick: {@code RotaryTableBlockEntity.MAST_HEIGHT} stacked over a Rotary Table. */
public class DerrickMastBlock extends Block {

    private static final VoxelShape SHAPE = Block.box(1, 0, 1, 15, 16, 15);

    public DerrickMastBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }
}
