package com.more_recipes.even_more_recipes.infrastructure.decor.modern;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A Steel frame (twelve edges, open inside) that pipes and shafts run through. {@code axis} is horizontal. */
public class PipeRackBlock extends Block {

    public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.HORIZONTAL_AXIS;

    private static final VoxelShape X_SHAPE = frame(true);
    private static final VoxelShape Z_SHAPE = frame(false);

    public PipeRackBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(AXIS, Direction.Axis.X));
    }

    /** Ring frames at both ends (2 px thick) joined by four corner rails. */
    private static VoxelShape frame(boolean alongX) {
        double[][] boxes = {
            { 0, 0, 0, 2, 2, 16 }, { 0, 14, 0, 2, 16, 16 }, { 0, 2, 0, 2, 14, 2 }, { 0, 2, 14, 2, 14, 16 },
            { 14, 0, 0, 16, 2, 16 }, { 14, 14, 0, 16, 16, 16 }, { 14, 2, 0, 16, 14, 2 }, { 14, 2, 14, 16, 14, 16 },
            { 2, 0, 0, 14, 2, 2 }, { 2, 0, 14, 14, 2, 16 }, { 2, 14, 0, 14, 16, 2 }, { 2, 14, 14, 14, 16, 16 } };
        VoxelShape shape = Shapes.empty();
        for (double[] b : boxes)
            shape = Shapes.or(shape, alongX ? Block.box(b[0], b[1], b[2], b[3], b[4], b[5])
                : Block.box(b[2], b[1], b[0], b[5], b[4], b[3]));
        return shape;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AXIS);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction.Axis axis = context.getHorizontalDirection().getAxis();
        return defaultBlockState().setValue(AXIS, axis);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(AXIS) == Direction.Axis.X ? X_SHAPE : Z_SHAPE;
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return rotation == Rotation.CLOCKWISE_90 || rotation == Rotation.COUNTERCLOCKWISE_90
            ? state.setValue(AXIS, state.getValue(AXIS) == Direction.Axis.X ? Direction.Axis.Z : Direction.Axis.X) : state;
    }
}
