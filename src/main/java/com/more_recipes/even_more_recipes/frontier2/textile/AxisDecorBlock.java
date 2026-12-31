package com.more_recipes.even_more_recipes.frontier2.textile;

import com.more_recipes.even_more_recipes.util.Rotations;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Hammock and Bunting: a decor block that runs along the X or Z axis (the one the player faces), with one shape per axis. */
public class AxisDecorBlock extends Block {

    public static final EnumProperty<Axis> AXIS = BlockStateProperties.HORIZONTAL_AXIS;

    private final VoxelShape shapeX;
    private final VoxelShape shapeZ;

    public AxisDecorBlock(Properties properties, VoxelShape shapeX, VoxelShape shapeZ) {
        super(properties);
        this.shapeX = shapeX;
        this.shapeZ = shapeZ;
        registerDefaultState(stateDefinition.any().setValue(AXIS, Axis.X));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AXIS);
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return Rotations.axis(state, AXIS, rotation);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(AXIS, context.getHorizontalDirection().getAxis());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(AXIS) == Axis.X ? shapeX : shapeZ;
    }
}
