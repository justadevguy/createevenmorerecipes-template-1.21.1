package com.more_recipes.even_more_recipes.components.gadgets;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The Fibre Light Pipe: a thin glass-fibre pipe that glows. Its {@code level} (0 to 15, also its light level) is the strongest
 * redstone signal reaching any face, or the level of a neighbouring pipe minus one, so a lit pipe carries light up to 15 blocks
 * away from a redstone source. It gives no signal of its own (a decorative lamp line that cannot feed back into a circuit).
 * Event-driven: it only recomputes on placement and neighbour updates, never on a timer and never by scanning an area. Arms
 * point at neighbouring pipes and at signal sources.
 */
public class FibreLightPipeBlock extends Block {

    public static final IntegerProperty LEVEL = IntegerProperty.create("level", 0, 15);
    private static final BooleanProperty[] SIDES = new BooleanProperty[6];
    private static final VoxelShape CORE = Block.box(6, 6, 6, 10, 10, 10);
    private static final VoxelShape[] ARMS = new VoxelShape[6];

    static {
        SIDES[Direction.NORTH.ordinal()] = PipeBlock.NORTH;
        SIDES[Direction.EAST.ordinal()] = PipeBlock.EAST;
        SIDES[Direction.SOUTH.ordinal()] = PipeBlock.SOUTH;
        SIDES[Direction.WEST.ordinal()] = PipeBlock.WEST;
        SIDES[Direction.UP.ordinal()] = PipeBlock.UP;
        SIDES[Direction.DOWN.ordinal()] = PipeBlock.DOWN;
        ARMS[Direction.NORTH.ordinal()] = Block.box(6, 6, 0, 10, 10, 6);
        ARMS[Direction.SOUTH.ordinal()] = Block.box(6, 6, 10, 10, 10, 16);
        ARMS[Direction.WEST.ordinal()] = Block.box(0, 6, 6, 6, 10, 10);
        ARMS[Direction.EAST.ordinal()] = Block.box(10, 6, 6, 16, 10, 10);
        ARMS[Direction.UP.ordinal()] = Block.box(6, 10, 6, 10, 16, 10);
        ARMS[Direction.DOWN.ordinal()] = Block.box(6, 0, 6, 10, 6, 10);
    }

    public FibreLightPipeBlock(Properties properties) {
        super(properties);
        BlockState state = defaultBlockState().setValue(LEVEL, 0);
        for (BooleanProperty side : SIDES)
            state = state.setValue(side, false);
        registerDefaultState(state);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LEVEL);
        for (BooleanProperty side : SIDES)
            builder.add(side);
    }

    /** Whether the block at the far side of {@code side} gets an arm: another pipe or a redstone source. */
    private boolean connects(BlockState neighbour) {
        return neighbour.getBlock() instanceof FibreLightPipeBlock || neighbour.isSignalSource();
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = defaultBlockState();
        for (Direction d : Direction.values())
            state = state.setValue(SIDES[d.ordinal()], connects(level.getBlockState(pos.relative(d))));
        return state.setValue(LEVEL, target(level, pos));
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighbour, LevelAccessor level,
                                     BlockPos pos, BlockPos neighbourPos) {
        return state.setValue(SIDES[direction.ordinal()], connects(neighbour));
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean movedByPiston) {
        refresh(level, pos, state);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos from, boolean movedByPiston) {
        refresh(level, pos, state);
    }

    private static void refresh(Level level, BlockPos pos, BlockState state) {
        if (level.isClientSide)
            return;
        int target = target(level, pos);
        if (target != state.getValue(LEVEL))
            level.setBlock(pos, state.setValue(LEVEL, target), Block.UPDATE_ALL);
    }

    /** The strongest signal on any face, or a neighbouring pipe's level minus one. */
    static int target(Level level, BlockPos pos) {
        int best = level.getBestNeighborSignal(pos);
        for (Direction d : Direction.values()) {
            BlockState n = level.getBlockState(pos.relative(d));
            if (n.getBlock() instanceof FibreLightPipeBlock)
                best = Math.max(best, n.getValue(LEVEL) - 1);
        }
        return best;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        VoxelShape shape = CORE;
        for (Direction d : Direction.values())
            if (state.getValue(SIDES[d.ordinal()]))
                shape = Shapes.or(shape, ARMS[d.ordinal()]);
        return shape;
    }
}
