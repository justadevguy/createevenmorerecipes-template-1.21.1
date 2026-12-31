package com.more_recipes.even_more_recipes.fluids.steelb;

import java.util.Locale;
import java.util.function.Predicate;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A segment of a Prilling or Cooling Tower: a plain block (no block entity) whose {@code shape} joins it to the
 * segments above and below and to the base, like the Distillation Segment: {@code top} (joined below only, the cap),
 * {@code middle}, {@code bottom} (joined above only) and {@code single}. The base scans upward and counts the
 * consecutive segments of its own kind; a segment that changes tells the base through {@link TowerBase#requestScan}.
 */
public class TowerSegmentBlock extends Block {

    public enum Shape implements StringRepresentable {
        SINGLE, BOTTOM, MIDDLE, TOP;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }

        static Shape of(boolean joinedBelow, boolean joinedAbove) {
            if (joinedBelow)
                return joinedAbove ? MIDDLE : TOP;
            return joinedAbove ? BOTTOM : SINGLE;
        }
    }

    public static final EnumProperty<Shape> SHAPE = EnumProperty.create("shape", Shape.class);

    private static final VoxelShape CORE = Block.box(2, 0, 2, 14, 16, 14);
    private static final VoxelShape CAP_TOP = Block.box(1, 13, 1, 15, 16, 15);
    private static final VoxelShape CAP_BOTTOM = Block.box(1, 0, 1, 15, 3, 15);
    private static final VoxelShape[] SHAPES = {
        Shapes.or(CORE, CAP_TOP, CAP_BOTTOM), Shapes.or(CORE, CAP_BOTTOM), CORE, Shapes.or(CORE, CAP_TOP)};

    private final Predicate<BlockState> base;

    /** {@code base}: the tower bases this segment stands on (called only once blocks are registered). */
    public TowerSegmentBlock(Properties properties, Predicate<BlockState> base) {
        super(properties);
        this.base = base;
        registerDefaultState(defaultBlockState().setValue(SHAPE, Shape.SINGLE));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(SHAPE);
        super.createBlockStateDefinition(builder);
    }

    private boolean joinsBelow(BlockState below) {
        return below.is(this) || base.test(below);
    }

    private boolean joinsAbove(BlockState above) {
        return above.is(this);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        return defaultBlockState().setValue(SHAPE,
            Shape.of(joinsBelow(level.getBlockState(pos.below())), joinsAbove(level.getBlockState(pos.above()))));
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighbour, LevelAccessor level,
                                     BlockPos pos, BlockPos neighbourPos) {
        if (direction.getAxis() != Direction.Axis.Y)
            return state;
        Shape current = state.getValue(SHAPE);
        boolean below = direction == Direction.DOWN ? joinsBelow(neighbour) : current == Shape.MIDDLE || current == Shape.TOP;
        boolean above = direction == Direction.UP ? joinsAbove(neighbour) : current == Shape.MIDDLE || current == Shape.BOTTOM;
        return state.setValue(SHAPE, Shape.of(below, above));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES[state.getValue(SHAPE).ordinal()];
    }

    /** Walks down through the stack and tells the base. */
    private void notifyBase(Level level, BlockPos pos) {
        BlockPos cursor = pos.below();
        for (int i = 0; i < 16 && level.getBlockState(cursor).is(this); i++)
            cursor = cursor.below();
        if (level.getBlockEntity(cursor) instanceof TowerBase tower)
            tower.requestScan();
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        super.neighborChanged(state, level, pos, block, fromPos, isMoving);
        if (!level.isClientSide)
            notifyBase(level, pos);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        super.onPlace(state, level, pos, oldState, isMoving);
        if (!level.isClientSide)
            notifyBase(level, pos);
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
