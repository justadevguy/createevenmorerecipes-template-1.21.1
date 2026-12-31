package com.more_recipes.even_more_recipes.steelvariants;

import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Transformer and pylon decor: a shaped block that keeps the axis it was placed along (the transformer and mast ignore it). */
public class ElectricalDecorBlock extends RotatedPillarBlock {

    private final Function<Direction.Axis, VoxelShape> shape;

    public ElectricalDecorBlock(Properties properties, Function<Direction.Axis, VoxelShape> shape) {
        super(properties);
        this.shape = shape;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shape.apply(state.getValue(AXIS));
    }
}
