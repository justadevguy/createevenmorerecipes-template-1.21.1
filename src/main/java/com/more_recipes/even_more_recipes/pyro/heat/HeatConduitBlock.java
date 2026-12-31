package com.more_recipes.even_more_recipes.pyro.heat;

import java.util.EnumMap;
import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A Heat Conduit: an insulated pipe that carries the heat of the heater under it to a {@link HeatVentBlock} (see
 * {@link HeatConduits}). No block entity; the six arms show which neighbours it joins (conduits, vents, heaters below).
 */
public class HeatConduitBlock extends Block {

    public static final Map<Direction, BooleanProperty> ARMS = PipeBlock.PROPERTY_BY_DIRECTION;
    private static final VoxelShape CORE = Block.box(4, 4, 4, 12, 12, 12);
    private static final Map<Direction, VoxelShape> ARM_SHAPES = new EnumMap<>(Direction.class);
    private static final VoxelShape[] SHAPES = new VoxelShape[64];

    static {
        ARM_SHAPES.put(Direction.DOWN, Block.box(5, 0, 5, 11, 4, 11));
        ARM_SHAPES.put(Direction.UP, Block.box(5, 12, 5, 11, 16, 11));
        ARM_SHAPES.put(Direction.NORTH, Block.box(5, 5, 0, 11, 11, 4));
        ARM_SHAPES.put(Direction.SOUTH, Block.box(5, 5, 12, 11, 11, 16));
        ARM_SHAPES.put(Direction.WEST, Block.box(0, 5, 5, 4, 11, 11));
        ARM_SHAPES.put(Direction.EAST, Block.box(12, 5, 5, 16, 11, 11));
        for (int mask = 0; mask < 64; mask++) {
            VoxelShape shape = CORE;
            for (Direction dir : Direction.values())
                if ((mask & (1 << dir.ordinal())) != 0)
                    shape = Shapes.or(shape, ARM_SHAPES.get(dir));
            SHAPES[mask] = shape;
        }
    }

    private final int reach;

    public HeatConduitBlock(Properties properties) {
        this(properties, HeatConduits.MAX_CONDUITS);
    }

    public HeatConduitBlock(Properties properties, int reach) {
        super(properties);
        this.reach = reach;
        BlockState state = stateDefinition.any();
        for (BooleanProperty arm : ARMS.values())
            state = state.setValue(arm, false);
        registerDefaultState(state);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ARMS.values().toArray(new BooleanProperty[0]));
    }

    /** Whether a conduit at {@code pos} joins the neighbour on {@code dir}. */
    /** How many conduit pieces a line of this kind carries heat over. */
    public int reach() {
        return reach;
    }

    private static boolean joins(BlockState neighbour, Direction dir) {
        if (HeatConduits.isConduit(neighbour) || neighbour.getBlock() instanceof HeatVentBlock && dir == Direction.UP)
            return true;
        return dir == Direction.DOWN && HeatConduits.isHeater(neighbour);
    }

    private BlockState connect(BlockState state, LevelAccessor level, BlockPos pos) {
        for (Direction dir : Direction.values())
            state = state.setValue(ARMS.get(dir), joins(level.getBlockState(pos.relative(dir)), dir));
        return state;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return connect(defaultBlockState(), context.getLevel(), context.getClickedPos());
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction dir, BlockState neighbour, LevelAccessor level, BlockPos pos,
                                     BlockPos neighbourPos) {
        return state.setValue(ARMS.get(dir), joins(neighbour, dir));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        int mask = 0;
        for (Direction dir : Direction.values())
            if (state.getValue(ARMS.get(dir)))
                mask |= 1 << dir.ordinal();
        return SHAPES[mask];
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
