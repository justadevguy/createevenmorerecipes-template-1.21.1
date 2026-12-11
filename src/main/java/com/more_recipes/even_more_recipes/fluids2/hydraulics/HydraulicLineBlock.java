package com.more_recipes.even_more_recipes.fluids2.hydraulics;

import java.util.EnumMap;
import java.util.Map;

import com.simibubi.create.content.equipment.wrench.IWrenchable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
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
 * A Hydraulic Line (Cast Iron or Steel): a pipe-style block with six sides. A side is {@code link} when a line or a
 * hydraulic machine is next to it, {@code none} when nothing is, and {@code cut} after a click with a Wrench (a cut
 * side never links, from either block). The lines carry no fluid: the network they make is built by
 * {@link HydraulicNetworks} and cached until a block changes.
 */
public class HydraulicLineBlock extends Block implements IWrenchable {

    /** What one side of a line does. */
    public enum Connection implements StringRepresentable {
        NONE("none"), LINK("link"), CUT("cut");

        private final String name;

        Connection(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }

    public static final EnumProperty<Connection> NORTH = EnumProperty.create("north", Connection.class);
    public static final EnumProperty<Connection> EAST = EnumProperty.create("east", Connection.class);
    public static final EnumProperty<Connection> SOUTH = EnumProperty.create("south", Connection.class);
    public static final EnumProperty<Connection> WEST = EnumProperty.create("west", Connection.class);
    public static final EnumProperty<Connection> UP = EnumProperty.create("up", Connection.class);
    public static final EnumProperty<Connection> DOWN = EnumProperty.create("down", Connection.class);

    private static final Map<Direction, EnumProperty<Connection>> PROPS = new EnumMap<>(Direction.class);
    /** One shape per combination of linked sides (bit i = Direction.values()[i]). */
    private static final VoxelShape[] SHAPES = new VoxelShape[64];

    static {
        PROPS.put(Direction.NORTH, NORTH);
        PROPS.put(Direction.EAST, EAST);
        PROPS.put(Direction.SOUTH, SOUTH);
        PROPS.put(Direction.WEST, WEST);
        PROPS.put(Direction.UP, UP);
        PROPS.put(Direction.DOWN, DOWN);
        VoxelShape core = Block.box(4, 4, 4, 12, 12, 12);
        VoxelShape[] arms = new VoxelShape[6];
        arms[Direction.NORTH.ordinal()] = Block.box(5, 5, 0, 11, 11, 4);
        arms[Direction.SOUTH.ordinal()] = Block.box(5, 5, 12, 11, 11, 16);
        arms[Direction.EAST.ordinal()] = Block.box(12, 5, 5, 16, 11, 11);
        arms[Direction.WEST.ordinal()] = Block.box(0, 5, 5, 4, 11, 11);
        arms[Direction.UP.ordinal()] = Block.box(5, 12, 5, 11, 16, 11);
        arms[Direction.DOWN.ordinal()] = Block.box(5, 0, 5, 11, 4, 11);
        for (int mask = 0; mask < 64; mask++) {
            VoxelShape shape = core;
            for (Direction d : Direction.values())
                if ((mask & (1 << d.ordinal())) != 0)
                    shape = Shapes.or(shape, arms[d.ordinal()]);
            SHAPES[mask] = shape;
        }
    }

    private final HydraulicTier tier;

    public HydraulicLineBlock(Properties properties, HydraulicTier tier) {
        super(properties);
        this.tier = tier;
        BlockState state = stateDefinition.any();
        for (EnumProperty<Connection> p : PROPS.values())
            state = state.setValue(p, Connection.NONE);
        registerDefaultState(state);
    }

    public HydraulicTier tier() {
        return tier;
    }

    public static EnumProperty<Connection> prop(Direction side) {
        return PROPS.get(side);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(NORTH, EAST, SOUTH, WEST, UP, DOWN);
    }

    /** Whether a block in direction {@code side} of a line would link to it. */
    public static boolean links(BlockState neighbour, Direction side) {
        if (neighbour.getBlock() instanceof HydraulicLineBlock)
            return neighbour.getValue(prop(side.getOpposite())) != Connection.CUT;
        return neighbour.getBlock() instanceof HydraulicPort;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = defaultBlockState();
        for (Direction d : Direction.values())
            state = state.setValue(prop(d),
                links(context.getLevel().getBlockState(context.getClickedPos().relative(d)), d) ? Connection.LINK : Connection.NONE);
        return state;
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighbourState, LevelAccessor level,
                                     BlockPos pos, BlockPos neighbourPos) {
        EnumProperty<Connection> p = prop(direction);
        if (state.getValue(p) == Connection.CUT)
            return state;
        return state.setValue(p, links(neighbourState, direction) ? Connection.LINK : Connection.NONE);
    }

    /** A Wrench on a side cuts it, and on a cut side joins it again. */
    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Direction face = context.getClickedFace();
        EnumProperty<Connection> p = prop(face);
        BlockState next;
        if (state.getValue(p) == Connection.CUT)
            next = state.setValue(p, links(level.getBlockState(pos.relative(face)), face) ? Connection.LINK : Connection.NONE);
        else
            next = state.setValue(p, Connection.CUT);
        if (!level.isClientSide) {
            level.setBlock(pos, next, Block.UPDATE_ALL);
            level.playSound(null, pos, SoundEvents.COPPER_PLACE, SoundSource.BLOCKS, 0.7f, 1.2f);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        int mask = 0;
        for (Direction d : Direction.values())
            if (state.getValue(prop(d)) == Connection.LINK)
                mask |= 1 << d.ordinal();
        return SHAPES[mask];
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        HydraulicNetworks.invalidate(level, pos);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        super.onRemove(state, level, pos, newState, movedByPiston);
        HydraulicNetworks.invalidate(level, pos);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        super.neighborChanged(state, level, pos, block, fromPos, isMoving);
        HydraulicNetworks.invalidate(level, pos);
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
