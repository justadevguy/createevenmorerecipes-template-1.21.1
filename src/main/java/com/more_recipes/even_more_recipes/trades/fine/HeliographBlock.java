package com.more_recipes.even_more_recipes.trades.fine;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import com.mojang.serialization.MapCodec;

/**
 * The Heliograph (chat 8, Brass; stretch): a mirror on a post that sends a redstone signal to another Heliograph in a straight line
 * of sight, by sunlight. A Heliograph with a redstone signal in, under open sky, in daytime and not in the rain, is {@code SENDING}:
 * the Heliograph it faces (within {@link #RANGE} blocks, no opaque block between, facing back) is {@code RECEIVING} and powers
 * redstone (15). No block entity and no per-tick work: it checks once a second ({@link #CHECK}) and only while there is a signal
 * in or a signal received.
 */
public class HeliographBlock extends HorizontalDirectionalBlock {

    public static final MapCodec<HeliographBlock> CODEC = simpleCodec(HeliographBlock::new);
    public static final BooleanProperty SENDING = BooleanProperty.create("sending");
    public static final BooleanProperty RECEIVING = BooleanProperty.create("receiving");
    public static final int RANGE = 24;
    public static final int CHECK = 20;

    private static final VoxelShape SHAPE = Block.box(3, 0, 3, 13, 15, 13);

    public HeliographBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(SENDING, false).setValue(RECEIVING, false));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, SENDING, RECEIVING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return state.getValue(RECEIVING) ? 15 : 0;
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        if (!level.isClientSide)
            wake(level, pos);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        if (!level.isClientSide)
            wake(level, pos);
    }

    private void wake(Level level, BlockPos pos) {
        if (!level.getBlockTicks().hasScheduledTick(pos, this))
            level.scheduleTick(pos, this, 1);
    }

    /** The position of the Heliograph at the end of the line of sight from {@code from} along {@code dir}, or null. */
    private BlockPos partner(Level level, BlockPos from, Direction dir, boolean needSending) {
        for (int i = 1; i <= RANGE; i++) {
            BlockPos p = from.relative(dir, i);
            if (!level.isLoaded(p))
                return null;
            BlockState s = level.getBlockState(p);
            if (s.is(this))
                return s.getValue(FACING) == dir.getOpposite() && (!needSending || s.getValue(SENDING)) ? p : null;
            if (s.isSolidRender(level, p))
                return null;
        }
        return null;
    }

    private static boolean sunny(Level level, BlockPos pos) {
        return level.isDay() && level.canSeeSky(pos.above()) && !level.isRainingAt(pos.above());
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        Direction facing = state.getValue(FACING);
        boolean signal = level.hasNeighborSignal(pos);
        boolean sending = signal && sunny(level, pos);
        boolean receiving = state.getValue(RECEIVING) && partner(level, pos, facing, true) != null;
        BlockState now = state;
        if (sending != state.getValue(SENDING) || receiving != state.getValue(RECEIVING)) {
            now = state.setValue(SENDING, sending).setValue(RECEIVING, receiving);
            level.setBlock(pos, now, 3);
        }
        if (sending) {
            BlockPos other = partner(level, pos, facing, false);
            if (other != null) {
                BlockState target = level.getBlockState(other);
                if (!target.getValue(RECEIVING))
                    level.setBlock(other, target.setValue(RECEIVING, true), 3);
                wake(level, other);
            }
        }
        if (signal || receiving)
            level.scheduleTick(pos, this, CHECK);
    }
}
