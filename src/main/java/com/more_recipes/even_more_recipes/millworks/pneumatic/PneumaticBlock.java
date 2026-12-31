package com.more_recipes.even_more_recipes.millworks.pneumatic;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.more_recipes.even_more_recipes.util.Rotations;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Base of the three parts of the Pneumatic Tube network. Six boolean properties ({@code north} .. {@code down}, the
 * vanilla pipe ones) say which sides are connected: a side connects to a neighbouring part that also connects to us,
 * and to the front of an Air Compressor. They are the whole connection information: {@link PneumaticNetwork} reads them.
 */
public abstract class PneumaticBlock<T extends PneumaticNodeBlockEntity> extends Block implements IBE<T>, IWrenchable {

    public static final BooleanProperty[] CONNECTION = new BooleanProperty[6];

    static {
        for (Direction dir : Direction.values())
            CONNECTION[dir.get3DDataValue()] = PipeBlock.PROPERTY_BY_DIRECTION.get(dir);
    }

    private final Map<Integer, VoxelShape> shapes = new ConcurrentHashMap<>();

    protected PneumaticBlock(Properties properties) {
        super(properties);
        BlockState state = stateDefinition.any();
        for (BooleanProperty property : CONNECTION)
            state = state.setValue(property, false);
        registerDefaultState(state);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        for (BooleanProperty property : CONNECTION)
            builder.add(property);
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return Rotations.connections(state, CONNECTION, rotation::rotate);
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return Rotations.connections(state, CONNECTION, mirror::mirror);
    }

    public static boolean connected(BlockState state, Direction side) {
        return state.hasProperty(CONNECTION[side.get3DDataValue()]) && state.getValue(CONNECTION[side.get3DDataValue()]);
    }

    /** Bit mask of the connected sides ({@code 1 << direction.get3DDataValue()}). */
    public static int mask(BlockState state) {
        int mask = 0;
        for (Direction dir : Direction.values())
            if (connected(state, dir))
                mask |= 1 << dir.get3DDataValue();
        return mask;
    }

    /** Whether this part (in this state) can connect through {@code side}. */
    protected boolean canConnect(BlockState state, Direction side) {
        return true;
    }

    /**
     * The lane this part belongs to: parts only connect to parts of the same lane, so two tube systems built on this
     * class never join. 0 = Millworks item tubes, 1 = Logistics II package tubes, 2 = Overhead Rails (trolleys). Air
     * Compressors power lanes 0 and 1 ({@link AirCompressorBlock#powersLane}); the trolley Drive Wheel powers lane 2.
     */
    public int lane() {
        return 0;
    }

    /** The lane of the trolley rails (Overhead Rail, Rail Switch, Trolley Depot, Loading Station); see {@code trolley/}. */
    public static final int TROLLEY_LANE = 2;
    /** Trolleys in flight on a trolley line that has no rail (a Frontier rail's number; rails of a higher tier raise it). */
    public static final int TROLLEY_BASE_IN_FLIGHT = 8;

    /** Most stacks in flight in a network of this lane (read from the part a network is built from). */
    public int maxInFlight() {
        return PneumaticNodeBlockEntity.MAX_IN_FLIGHT;
    }

    private boolean neighbourConnects(BlockState neighbour, Direction sideOfNeighbour) {
        Block block = neighbour.getBlock();
        if (block instanceof PneumaticBlock<?> part)
            return part.lane() == lane() && part.canConnect(neighbour, sideOfNeighbour);
        return block instanceof AirCompressorBlock compressor && compressor.powersLane(lane())
            && neighbour.getValue(AirCompressorBlock.FACING) == sideOfNeighbour;
    }

    /** The state with its connections worked out from the surroundings. */
    protected BlockState withConnections(BlockState state, BlockGetter level, BlockPos pos) {
        for (Direction dir : Direction.values())
            state = state.setValue(CONNECTION[dir.get3DDataValue()],
                canConnect(state, dir) && neighbourConnects(level.getBlockState(pos.relative(dir)), dir.getOpposite()));
        return state;
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighbour, LevelAccessor level,
                                     BlockPos pos, BlockPos neighbourPos) {
        return state.setValue(CONNECTION[direction.get3DDataValue()],
            canConnect(state, direction) && neighbourConnects(neighbour, direction.getOpposite()));
    }

    /** Anything that changes next to a part (a part, a fan, a compressor) may change the network: it is rebuilt when next needed. */
    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean moving) {
        super.neighborChanged(state, level, pos, block, fromPos, moving);
        if (!level.isClientSide && getBlockEntity(level, pos) != null)
            getBlockEntity(level, pos).invalidateNetwork();
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
        IBE.onRemove(state, level, pos, newState);
    }

    // ---- Shape --------------------------------------------------------------------------------------------------

    /** Low edge of the connection arms in pixels (5 to 11 by default; {@link #armMax()} is {@code 16 - armMin()}). */
    protected int armMin() {
        return 5;
    }

    protected int armMax() {
        return 16 - armMin();
    }

    /** The block's centre, and anything fixed to it (the endpoint's flange); the connection arms are added by this class. */
    protected abstract VoxelShape coreShape(BlockState state);

    /** Extra part of the shape key ({@code 0} when the core never changes). */
    protected int coreKey(BlockState state) {
        return 0;
    }

    protected static VoxelShape arm(Direction dir, int min, int max, int reach) {
        int[] from = {min, min, min};
        int[] to = {max, max, max};
        int axis = dir.getAxis().ordinal();
        if (dir.getAxisDirection() == Direction.AxisDirection.POSITIVE) {
            from[axis] = 16 - reach;
            to[axis] = 16;
        } else {
            from[axis] = 0;
            to[axis] = reach;
        }
        return Block.box(from[0], from[1], from[2], to[0], to[1], to[2]);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shapes.computeIfAbsent(mask(state) | coreKey(state) << 6, key -> {
            VoxelShape shape = coreShape(state);
            for (Direction dir : Direction.values())
                if (connected(state, dir))
                    shape = Shapes.or(shape, arm(dir, armMin(), armMax(), 6));
            return shape;
        });
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        return true;
    }

    @Override
    protected float getShadeBrightness(BlockState state, BlockGetter level, BlockPos pos) {
        return 1.0f;
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
