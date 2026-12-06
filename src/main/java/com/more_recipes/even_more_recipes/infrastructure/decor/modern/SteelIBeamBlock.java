package com.more_recipes.even_more_recipes.infrastructure.decor.modern;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The Steel I-Beam: a plain axis block (Create's GirderBlock hard-codes its own block in its neighbour checks, so it
 * is not subclassed). A horizontal beam gets a joint post on {@code top} / {@code bottom} when a vertical beam is
 * directly above / below it.
 */
public class SteelIBeamBlock extends Block {

    public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.AXIS;
    public static final BooleanProperty TOP = BooleanProperty.create("top");
    public static final BooleanProperty BOTTOM = BooleanProperty.create("bottom");

    private static final VoxelShape X_SHAPE = Shapes.or(Block.box(0, 13, 3, 16, 16, 13), Block.box(0, 3, 6, 16, 13, 10),
        Block.box(0, 0, 3, 16, 3, 13));
    private static final VoxelShape Z_SHAPE = Shapes.or(Block.box(3, 13, 0, 13, 16, 16), Block.box(6, 3, 0, 10, 13, 16),
        Block.box(3, 0, 0, 13, 3, 16));
    private static final VoxelShape Y_SHAPE = Shapes.or(Block.box(3, 0, 0, 13, 16, 3), Block.box(6, 0, 3, 10, 16, 13),
        Block.box(3, 0, 13, 13, 16, 16));
    private static final VoxelShape POST_TOP = Block.box(5, 13, 5, 11, 16, 11);
    private static final VoxelShape POST_BOTTOM = Block.box(5, 0, 5, 11, 3, 11);

    public SteelIBeamBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(AXIS, Direction.Axis.X).setValue(TOP, false)
            .setValue(BOTTOM, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AXIS, TOP, BOTTOM);
    }

    private static boolean isVerticalBeam(BlockState state) {
        return state.getBlock() instanceof SteelIBeamBlock && state.getValue(AXIS) == Direction.Axis.Y;
    }

    private static BlockState withJoints(LevelAccessor level, BlockPos pos, BlockState state) {
        if (state.getValue(AXIS) == Direction.Axis.Y)
            return state.setValue(TOP, false).setValue(BOTTOM, false);
        return state.setValue(TOP, isVerticalBeam(level.getBlockState(pos.above())))
            .setValue(BOTTOM, isVerticalBeam(level.getBlockState(pos.below())));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = defaultBlockState().setValue(AXIS, context.getClickedFace().getAxis());
        return withJoints(context.getLevel(), context.getClickedPos(), state);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighbourState,
        LevelAccessor level, BlockPos pos, BlockPos neighbourPos) {
        if (direction.getAxis() == Direction.Axis.Y)
            return withJoints(level, pos, state);
        return state;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        VoxelShape shape = switch (state.getValue(AXIS)) {
            case X -> X_SHAPE;
            case Z -> Z_SHAPE;
            default -> Y_SHAPE;
        };
        if (state.getValue(TOP))
            shape = Shapes.or(shape, POST_TOP);
        if (state.getValue(BOTTOM))
            shape = Shapes.or(shape, POST_BOTTOM);
        return shape;
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        if (rotation == Rotation.CLOCKWISE_90 || rotation == Rotation.COUNTERCLOCKWISE_90) {
            Direction.Axis axis = state.getValue(AXIS);
            if (axis == Direction.Axis.X)
                return state.setValue(AXIS, Direction.Axis.Z);
            if (axis == Direction.Axis.Z)
                return state.setValue(AXIS, Direction.Axis.X);
        }
        return state;
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state;
    }
}
