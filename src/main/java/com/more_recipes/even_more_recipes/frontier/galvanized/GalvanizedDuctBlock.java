package com.more_recipes.even_more_recipes.frontier.galvanized;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A square sheet-metal duct, 12 x 12 px, running along its {@code axis}. {@code neg} / {@code pos} are true when
 * another duct on the same axis continues on that side; an unconnected end shows a flange collar and the dark opening.
 */
public class GalvanizedDuctBlock extends RotatedPillarBlock {

    public static final BooleanProperty NEG = BooleanProperty.create("neg");
    public static final BooleanProperty POS = BooleanProperty.create("pos");

    private static final VoxelShape X = Block.box(0, 2, 2, 16, 14, 14);
    private static final VoxelShape Y = Block.box(2, 0, 2, 14, 16, 14);
    private static final VoxelShape Z = Block.box(2, 2, 0, 14, 14, 16);

    public GalvanizedDuctBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(NEG, false).setValue(POS, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(NEG, POS);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(AXIS)) {
            case X -> X;
            case Z -> Z;
            default -> Y;
        };
    }

    private static boolean joins(LevelAccessor level, BlockPos pos, Direction.Axis axis, Direction side) {
        BlockState other = level.getBlockState(pos.relative(side));
        return other.getBlock() instanceof GalvanizedDuctBlock && other.getValue(AXIS) == axis;
    }

    private static BlockState withJoins(BlockState state, LevelAccessor level, BlockPos pos) {
        Direction.Axis axis = state.getValue(AXIS);
        return state.setValue(NEG, joins(level, pos, axis, Direction.fromAxisAndDirection(axis, Direction.AxisDirection.NEGATIVE)))
            .setValue(POS, joins(level, pos, axis, Direction.fromAxisAndDirection(axis, Direction.AxisDirection.POSITIVE)));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return withJoins(super.getStateForPlacement(context), context.getLevel(), context.getClickedPos());
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighbourState, LevelAccessor level,
        BlockPos pos, BlockPos neighbourPos) {
        return direction.getAxis() == state.getValue(AXIS) ? withJoins(state, level, pos) : state;
    }

    /** Rotating swaps the axis, so the connections are recomputed by the neighbour updates; keep them cleared meanwhile. */
    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        BlockState rotated = super.rotate(state, rotation);
        return rotated.getValue(AXIS) == state.getValue(AXIS) ? rotated : rotated.setValue(NEG, false).setValue(POS, false);
    }
}
