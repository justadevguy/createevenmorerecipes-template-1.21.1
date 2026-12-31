package com.more_recipes.even_more_recipes.water;

import com.more_recipes.even_more_recipes.util.HorizontalFacingBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * An open water channel that carries dropped items the way it faces. It is wet while water touches it, or for {@value #LENGTH} pieces
 * downstream of a wet flume; the reach is kept in the block state, so nothing ticks.
 */
public class ItemFlumeBlock extends HorizontalFacingBlock {
    public static final int LENGTH = 32;
    public static final IntegerProperty REACH = IntegerProperty.create("reach", 0, LENGTH);
    private static final double SPEED = 0.12;
    private static final VoxelShape FLOOR = Block.box(0, 0, 0, 16, 3, 16);
    private static final VoxelShape NORTH_SOUTH = Shapes.or(FLOOR, Block.box(0, 3, 0, 2, 9, 16), Block.box(14, 3, 0, 16, 9, 16));
    private static final VoxelShape EAST_WEST = Shapes.or(FLOOR, Block.box(0, 3, 0, 16, 9, 2), Block.box(0, 3, 14, 16, 9, 16));

    public ItemFlumeBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(REACH, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(REACH));
    }

    /** Placed, it flows the way the player looks; sneaking turns it round. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction look = context.getHorizontalDirection();
        BlockState state = defaultBlockState().setValue(FACING,
            context.getPlayer() != null && context.getPlayer().isShiftKeyDown() ? look.getOpposite() : look);
        return state.setValue(REACH, reach(context.getLevel(), context.getClickedPos(), state));
    }

    private int reach(Level level, BlockPos pos, BlockState state) {
        int best = 0;
        for (Direction side : Direction.values()) {
            if (side == Direction.DOWN)
                continue;
            BlockPos beside = pos.relative(side);
            if (level.getFluidState(beside).is(FluidTags.WATER))
                return LENGTH;
            BlockState other = level.getBlockState(beside);
            if (other.is(this) && beside.relative(other.getValue(FACING)).equals(pos))
                best = Math.max(best, other.getValue(REACH) - 1);
        }
        return best;
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos from, boolean moving) {
        if (!level.isClientSide)
            level.scheduleTick(pos, this, 2);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moving) {
        if (!level.isClientSide && !old.is(this))
            level.scheduleTick(pos, this, 2);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int reach = reach(level, pos, state);
        if (reach != state.getValue(REACH))
            level.setBlock(pos, state.setValue(REACH, reach), Block.UPDATE_ALL);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(FACING).getAxis() == Direction.Axis.Z ? NORTH_SOUTH : EAST_WEST;
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (!(entity instanceof ItemEntity item) || state.getValue(REACH) == 0)
            return;
        Direction flow = state.getValue(FACING);
        Vec3 motion = item.getDeltaMovement();
        // along the channel at a steady speed, drawn to its middle line
        double x = flow.getAxis() == Direction.Axis.X ? flow.getStepX() * SPEED : (pos.getX() + 0.5 - item.getX()) * 0.2;
        double z = flow.getAxis() == Direction.Axis.Z ? flow.getStepZ() * SPEED : (pos.getZ() + 0.5 - item.getZ()) * 0.2;
        item.setDeltaMovement(x, motion.y, z);
    }
}
