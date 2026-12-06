package com.more_recipes.even_more_recipes.industry.distillation;

import java.util.Locale;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A Distillation Segment: one level of the tower, with its own drain-only output tank
 * ({@link DistillationSegmentBlockEntity}). Its {@code shape} joins it to the blocks above and below so a stack reads
 * as one column: {@code top} (joined below only, the cap of the tower), {@code middle} (joined both ways),
 * {@code bottom} (joined above only) and {@code single} (on its own).
 * <p>
 * Meant to be subclassed by the other tower levels: any {@code DistillationSegmentBlock} (and the column base) joins
 * visually, and a subclass supplies its own block entity through {@link #getBlockEntityType()} and
 * {@link #getBlockEntityClass()}. The comparator output is the level's own tank fill.
 */
public class DistillationSegmentBlock extends Block implements IBE<DistillationSegmentBlockEntity>, IWrenchable {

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
        Shapes.or(CORE, CAP_TOP, CAP_BOTTOM),   // single
        Shapes.or(CORE, CAP_BOTTOM),            // bottom
        CORE,                                   // middle
        Shapes.or(CORE, CAP_TOP),               // top
    };

    public DistillationSegmentBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(SHAPE, Shape.SINGLE));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(SHAPE);
        super.createBlockStateDefinition(builder);
    }

    /** A segment joins down onto another segment (of any kind) or the column base. */
    protected static boolean joinsBelow(BlockState below) {
        return below.getBlock() instanceof DistillationSegmentBlock || below.getBlock() instanceof DistillationColumnBlock;
    }

    protected static boolean joinsAbove(BlockState above) {
        return above.getBlock() instanceof DistillationSegmentBlock;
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
        boolean below = direction == Direction.DOWN ? joinsBelow(neighbour)
            : current == Shape.MIDDLE || current == Shape.TOP;
        boolean above = direction == Direction.UP ? joinsAbove(neighbour)
            : current == Shape.MIDDLE || current == Shape.BOTTOM;
        return state.setValue(SHAPE, Shape.of(below, above));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES[state.getValue(SHAPE).ordinal()];
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        super.neighborChanged(state, level, pos, block, fromPos, isMoving);
        if (level.isClientSide)
            return;
        // The tower may have changed shape: forget the cached base and have the base look again.
        if (level.getBlockEntity(pos) instanceof DistillationSegmentBlockEntity segment) {
            segment.clearBaseCache();
            DistillationColumnBlockEntity base = segment.base();
            if (base != null)
                base.requestScan();
        }
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof DistillationLevel tower
            ? DistillationColumnBlock.fillSignal(tower.outputTank()) : 0;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        IBE.onRemove(state, level, pos, newState);
    }

    @Override
    public Class<DistillationSegmentBlockEntity> getBlockEntityClass() {
        return DistillationSegmentBlockEntity.class;
    }

    /** The block entity type of this block: a subclass returns its own (the type decides which class is created). */
    @Override
    public BlockEntityType<? extends DistillationSegmentBlockEntity> getBlockEntityType() {
        return Distillation.SEGMENT_BE.get();
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
