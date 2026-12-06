package com.more_recipes.even_more_recipes.infrastructure.heavy;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Vanilla Scaffolding with its own stability distance: DISTANCE runs 0 to {@link #UNSTABLE} (13), a block collapses at 13,
 * so a scaffold reaches 12 blocks sideways from a supported one (vanilla: 6). A copy of {@code ScaffoldingBlock} (which
 * hard-codes 7 and {@code Blocks.SCAFFOLDING}).
 */
public class SteelScaffoldingBlock extends Block implements SimpleWaterloggedBlock {

    /** DISTANCE of a block that is too far from any support: it falls. */
    public static final int UNSTABLE = 13;
    public static final IntegerProperty DISTANCE = IntegerProperty.create("distance", 0, UNSTABLE);
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    public static final BooleanProperty BOTTOM = BlockStateProperties.BOTTOM;

    private static final VoxelShape STABLE_SHAPE;
    private static final VoxelShape UNSTABLE_SHAPE;
    private static final VoxelShape UNSTABLE_SHAPE_BOTTOM = Block.box(0.0, 0.0, 0.0, 16.0, 2.0, 16.0);
    private static final VoxelShape BELOW_BLOCK = Shapes.block().move(0.0, -1.0, 0.0);

    static {
        VoxelShape top = Block.box(0.0, 14.0, 0.0, 16.0, 16.0, 16.0);
        VoxelShape p1 = Block.box(0.0, 0.0, 0.0, 2.0, 16.0, 2.0);
        VoxelShape p2 = Block.box(14.0, 0.0, 0.0, 16.0, 16.0, 2.0);
        VoxelShape p3 = Block.box(0.0, 0.0, 14.0, 2.0, 16.0, 16.0);
        VoxelShape p4 = Block.box(14.0, 0.0, 14.0, 16.0, 16.0, 16.0);
        STABLE_SHAPE = Shapes.or(top, p1, p2, p3, p4);
        VoxelShape r1 = Block.box(0.0, 0.0, 0.0, 2.0, 2.0, 16.0);
        VoxelShape r2 = Block.box(14.0, 0.0, 0.0, 16.0, 2.0, 16.0);
        VoxelShape r3 = Block.box(0.0, 0.0, 14.0, 16.0, 2.0, 16.0);
        VoxelShape r4 = Block.box(0.0, 0.0, 0.0, 16.0, 2.0, 2.0);
        UNSTABLE_SHAPE = Shapes.or(UNSTABLE_SHAPE_BOTTOM, STABLE_SHAPE, r2, r1, r4, r3);
    }

    public SteelScaffoldingBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(DISTANCE, UNSTABLE).setValue(WATERLOGGED, false)
            .setValue(BOTTOM, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(DISTANCE, WATERLOGGED, BOTTOM);
    }

    /** Climbable like vanilla scaffolding (sneaking on it, falling through it). */
    @Override
    public boolean isScaffolding(BlockState state, LevelReader level, BlockPos pos, LivingEntity entity) {
        return true;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (!context.isHoldingItem(state.getBlock().asItem()))
            return state.getValue(BOTTOM) ? UNSTABLE_SHAPE : STABLE_SHAPE;
        return Shapes.block();
    }

    @Override
    protected VoxelShape getInteractionShape(BlockState state, BlockGetter level, BlockPos pos) {
        return Shapes.block();
    }

    @Override
    protected boolean canBeReplaced(BlockState state, BlockPlaceContext context) {
        return context.getItemInHand().is(asItem());
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos pos = context.getClickedPos();
        Level level = context.getLevel();
        int distance = getDistance(level, pos);
        return defaultBlockState().setValue(WATERLOGGED, level.getFluidState(pos).getType() == Fluids.WATER)
            .setValue(DISTANCE, distance).setValue(BOTTOM, isBottom(level, pos, distance));
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        if (!level.isClientSide)
            level.scheduleTick(pos, this, 1);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction facing, BlockState facingState, LevelAccessor level,
                                     BlockPos pos, BlockPos facingPos) {
        if (state.getValue(WATERLOGGED))
            level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        if (!level.isClientSide())
            level.scheduleTick(pos, this, 1);
        return state;
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int distance = getDistance(level, pos);
        BlockState updated = state.setValue(DISTANCE, distance).setValue(BOTTOM, isBottom(level, pos, distance));
        if (updated.getValue(DISTANCE) == UNSTABLE) {
            if (state.getValue(DISTANCE) == UNSTABLE)
                FallingBlockEntity.fall(level, pos, updated);
            else
                level.destroyBlock(pos, true);
        } else if (state != updated) {
            level.setBlock(pos, updated, 3);
        }
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return getDistance(level, pos) < UNSTABLE;
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (context.isAbove(Shapes.block(), pos, true) && !context.isDescending())
            return STABLE_SHAPE;
        return state.getValue(DISTANCE) != 0 && state.getValue(BOTTOM) && context.isAbove(BELOW_BLOCK, pos, true)
            ? UNSTABLE_SHAPE_BOTTOM : Shapes.empty();
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    private boolean isBottom(BlockGetter level, BlockPos pos, int distance) {
        return distance > 0 && !level.getBlockState(pos.below()).is(this);
    }

    /** The stability distance a scaffold at {@code pos} would have: 0 on a solid top, else 1 more than its best neighbour. */
    public int getDistance(BlockGetter level, BlockPos pos) {
        BlockPos.MutableBlockPos cursor = pos.mutable().move(Direction.DOWN);
        BlockState below = level.getBlockState(cursor);
        int distance = UNSTABLE;
        if (below.is(this))
            distance = below.getValue(DISTANCE);
        else if (below.isFaceSturdy(level, cursor, Direction.UP))
            return 0;
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockState side = level.getBlockState(cursor.setWithOffset(pos, direction));
            if (side.is(this)) {
                distance = Math.min(distance, side.getValue(DISTANCE) + 1);
                if (distance == 1)
                    break;
            }
        }
        return distance;
    }
}
