package com.more_recipes.even_more_recipes.decor;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.Map;

import com.more_recipes.even_more_recipes.util.Rotations;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Decor made of boxes (tools/decor/gen_decor.py): stands still, or turns with a subclass. Holds water; may smoke. */
public class BoxDecorBlock extends Block implements SimpleWaterloggedBlock {

    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    protected final double[][] boxes;
    private final VoxelShape shape;
    private final boolean smokes;

    /** @param boxes {x0, y0, z0, x1, y1, z1} each, in pixels, of the model as it faces north (or stands upright) */
    public BoxDecorBlock(Properties properties, boolean smokes, double[]... boxes) {
        super(properties);
        this.boxes = boxes;
        this.smokes = smokes;
        shape = shape(boxes);
        registerDefaultState(defaultBlockState().setValue(WATERLOGGED, false));
    }

    static VoxelShape shape(double[][] boxes) {
        VoxelShape out = Shapes.empty();
        for (double[] b : boxes)
            out = Shapes.or(out, box(b[0], b[1], b[2], b[3], b[4], b[5]));
        return out.optimize();
    }

    /** Turned a quarter to the right, as a blockstate's y = 90. */
    static double[][] quarter(double[][] boxes) {
        return Arrays.stream(boxes).map(b -> new double[] {16 - b[5], b[1], b[0], 16 - b[2], b[4], b[3]}).toArray(double[][]::new);
    }

    /** Laid down with its top to the north, as a blockstate's x = 90. */
    static double[][] laid(double[][] boxes) {
        return Arrays.stream(boxes).map(b -> new double[] {b[0], b[2], 16 - b[4], b[3], b[5], 16 - b[1]}).toArray(double[][]::new);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(WATERLOGGED);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(WATERLOGGED, context.getLevel().getFluidState(context.getClickedPos()).is(Fluids.WATER));
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction side, BlockState other, LevelAccessor level, BlockPos pos, BlockPos otherPos) {
        if (state.getValue(WATERLOGGED))
            level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        return state;
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shape;
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (smokes && !state.getValue(WATERLOGGED) && random.nextInt(4) == 0 && level.getBlockState(pos.above()).isAir())
            CampfireBlock.makeParticles(level, pos, false, false);
    }

    /** Its front turns to the player, its back to the wall it is placed on. */
    public static class Facing extends BoxDecorBlock {

        public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;

        private final Map<Direction, VoxelShape> shapes = new EnumMap<>(Direction.class);

        public Facing(Properties properties, boolean smokes, double[]... boxes) {
            super(properties, smokes, boxes);
            double[][] turned = boxes;
            for (Direction side : new Direction[] {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST}) {
                shapes.put(side, shape(turned));
                turned = quarter(turned);
            }
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            super.createBlockStateDefinition(builder.add(FACING));
        }

        @Override
        public BlockState getStateForPlacement(BlockPlaceContext context) {
            return super.getStateForPlacement(context).setValue(FACING, context.getHorizontalDirection().getOpposite());
        }

        @Override
        protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            return shapes.get(state.getValue(FACING));
        }

        @Override
        protected BlockState rotate(BlockState state, Rotation rotation) {
            return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
        }

        @Override
        protected BlockState mirror(BlockState state, Mirror mirror) {
            return Rotations.facing(state, FACING, mirror);
        }
    }

    /** Lies along the face it is placed on, like a log. */
    public static class Pillar extends BoxDecorBlock {

        public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.AXIS;

        private final Map<Direction.Axis, VoxelShape> shapes = new EnumMap<>(Direction.Axis.class);

        public Pillar(Properties properties, boolean smokes, double[]... boxes) {
            super(properties, smokes, boxes);
            registerDefaultState(defaultBlockState().setValue(AXIS, Direction.Axis.Y));
            shapes.put(Direction.Axis.Y, shape(boxes));
            shapes.put(Direction.Axis.Z, shape(laid(boxes)));
            shapes.put(Direction.Axis.X, shape(quarter(laid(boxes))));
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            super.createBlockStateDefinition(builder.add(AXIS));
        }

        @Override
        public BlockState getStateForPlacement(BlockPlaceContext context) {
            return super.getStateForPlacement(context).setValue(AXIS, context.getClickedFace().getAxis());
        }

        @Override
        protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            return shapes.get(state.getValue(AXIS));
        }

        @Override
        protected BlockState rotate(BlockState state, Rotation rotation) {
            return RotatedPillarBlock.rotatePillar(state, rotation);
        }
    }
}
