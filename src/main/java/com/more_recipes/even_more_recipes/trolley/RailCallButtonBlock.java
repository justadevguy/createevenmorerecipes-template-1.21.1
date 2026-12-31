package com.more_recipes.even_more_recipes.trolley;

import com.more_recipes.even_more_recipes.util.Rotations;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import com.more_recipes.even_more_recipes.millworks.pneumatic.PneumaticNetwork;

import it.unimi.dsi.fastutil.longs.LongIterator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The Rail Call Button: stuck on a Loading Station in Load mode (or next to one), a click or a redstone pulse calls an empty
 * trolley. The nearest Trolley Depot of the line (Timetable Depots too) that stores one sends it with a one-stop route to
 * the station; the trolley is loaded there like any other and goes on. No scanning each tick: the search runs on the call.
 */
public class RailCallButtonBlock extends Block {

    /** The side of the support block the button sits on, pointing out of it. */
    public static final DirectionProperty FACING = BlockStateProperties.FACING;
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    private static final int PRESS_TICKS = 10;

    public RailCallButtonBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(POWERED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, POWERED);
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return Rotations.facing(state, FACING, rotation);
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return Rotations.facing(state, FACING, mirror);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getClickedFace());
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        Direction facing = state.getValue(FACING);
        BlockPos support = pos.relative(facing.getOpposite());
        return level.getBlockState(support).isFaceSturdy(level, support, facing) || level.getBlockEntity(support) instanceof RailPartBlockEntity;
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighbour,
                                     net.minecraft.world.level.LevelAccessor level, BlockPos pos, BlockPos neighbourPos) {
        return direction == state.getValue(FACING).getOpposite() && !state.canSurvive(level, pos)
            ? net.minecraft.world.level.block.Blocks.AIR.defaultBlockState() : state;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(FACING)) {
            case UP -> Block.box(5, 0, 5, 11, 3, 11);
            case DOWN -> Block.box(5, 13, 5, 11, 16, 11);
            case NORTH -> Block.box(5, 5, 13, 11, 11, 16);
            case SOUTH -> Block.box(5, 5, 0, 11, 11, 3);
            case WEST -> Block.box(13, 5, 5, 16, 11, 11);
            case EAST -> Block.box(0, 5, 5, 3, 11, 11);
        };
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        press(state, level, pos, player);
        return InteractionResult.SUCCESS;
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean moving) {
        if (!level.isClientSide && !state.getValue(POWERED) && level.hasNeighborSignal(pos))
            press(state, level, pos, null);
    }

    private void press(BlockState state, Level level, BlockPos pos, Player player) {
        boolean sent = call(level, pos, state.getValue(FACING));
        level.setBlock(pos, state.setValue(POWERED, true), 3);
        level.scheduleTick(pos, this, PRESS_TICKS);
        level.playSound(null, pos, SoundEvents.STONE_BUTTON_CLICK_ON, SoundSource.BLOCKS, 0.4f, sent ? 1.2f : 0.8f);
        if (player != null)
            player.displayClientMessage(Component.translatable(sent ? "createevenmorerecipes.trolley.call.sent"
                : "createevenmorerecipes.trolley.call.none"), true);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(POWERED))
            level.setBlock(pos, state.setValue(POWERED, false), 3);
    }

    /** The station this button calls to: the one it sits on, else a neighbouring one. */
    private static LoadingStationBlockEntity target(Level level, BlockPos pos, Direction facing) {
        if (level.getBlockEntity(pos.relative(facing.getOpposite())) instanceof LoadingStationBlockEntity station)
            return station;
        for (Direction dir : Direction.values())
            if (level.getBlockEntity(pos.relative(dir)) instanceof LoadingStationBlockEntity station)
                return station;
        return null;
    }

    /** Calls an empty trolley to the station; true when a depot sent one. */
    static boolean call(Level level, BlockPos pos, Direction facing) {
        LoadingStationBlockEntity station = target(level, pos, facing);
        if (station == null || station.mode() != StationMode.LOAD || station.holdsTrolley())
            return false;
        PneumaticNetwork network = station.network();
        List<TrolleyDepotBlockEntity> depots = new ArrayList<>();
        for (LongIterator it = network.partPositions().iterator(); it.hasNext();)
            if (level.getBlockEntity(BlockPos.of(it.nextLong())) instanceof TrolleyDepotBlockEntity depot && depot.hasEmptyTrolley())
                depots.add(depot);
        BlockPos target = station.getBlockPos();
        depots.sort(Comparator.comparingDouble(depot -> depot.getBlockPos().distSqr(target)));
        RouteData.Stop stop = Routes.stopOf(station);
        for (TrolleyDepotBlockEntity depot : depots)
            if (depot.dispatchTo(stop))
                return true;
        return false;
    }
}
