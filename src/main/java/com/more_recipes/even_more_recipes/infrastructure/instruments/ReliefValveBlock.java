package com.more_recipes.even_more_recipes.infrastructure.instruments;

import org.jetbrains.annotations.Nullable;

import com.mojang.serialization.MapCodec;
import com.more_recipes.even_more_recipes.tiered_fluids.FluidTier;
import com.more_recipes.even_more_recipes.tiered_fluids.TieredFluidBlock;
import com.more_recipes.even_more_recipes.util.Rotations;
import com.simibubi.create.content.fluids.FluidPropagator;
import com.simibubi.create.content.fluids.pipes.FluidPipeBlock;
import com.simibubi.create.content.fluids.pipes.IAxisPipe;
import com.simibubi.create.foundation.block.IBE;

import net.createmod.catnip.data.Iterate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.network.protocol.game.DebugPackets;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.ticks.TickPriority;
import net.createmod.catnip.math.VoxelShaper;

/**
 * An inline Steel pipe valve that opens by itself. FACING is the way the fluid leaves; the INPUT side is the opposite one
 * (the arrow on the model points along FACING). OPEN is set by the block entity from the fill of the fluid handler on the
 * input side.
 */
public class ReliefValveBlock extends DirectionalBlock implements IBE<ReliefValveBlockEntity>, IAxisPipe, TieredFluidBlock {

    public static final MapCodec<ReliefValveBlock> CODEC = simpleCodec(ReliefValveBlock::new);
    public static final BooleanProperty OPEN = BooleanProperty.create("open");

    /** Body along the pipe axis plus the spring housing on top, for FACING north. */
    private static final VoxelShaper SHAPE = VoxelShaper.forDirectional(
        Shapes.or(Block.box(3, 3, 0, 13, 13, 16), Block.box(5, 13, 4, 11, 16, 12)), Direction.NORTH);

    public ReliefValveBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(OPEN, false));
    }

    @Override
    protected MapCodec<? extends DirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    public FluidTier tier() {
        return FluidTier.STEEL;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(FACING, OPEN));
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return Rotations.facing(state, FACING, rotation);
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return Rotations.facing(state, FACING, mirror);
    }

    /** The side the fluid comes from. */
    public static Direction input(BlockState state) {
        return state.getValue(FACING).getOpposite();
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Axis preferred = null;
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        for (Direction side : Iterate.directions) {
            BlockPos neighbour = pos.relative(side);
            if (!FluidPipeBlock.canConnectTo(level, neighbour, level.getBlockState(neighbour), side)
                || TieredFluidBlock.isOtherNetwork(FluidTier.STEEL, level, neighbour, level.getBlockState(neighbour)))
                continue;
            if (preferred != null && preferred != side.getAxis()) {
                preferred = null;
                break;
            }
            preferred = side.getAxis();
        }
        Direction facing = context.getNearestLookingDirection();
        if (preferred != null && facing.getAxis() != preferred)
            facing = Direction.get(Direction.AxisDirection.POSITIVE, preferred);
        return defaultBlockState().setValue(FACING, facing);
    }

    @Override
    public Axis getAxis(BlockState state) {
        return state.getValue(FACING).getAxis();
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE.get(state.getValue(FACING));
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock()) && !level.isClientSide)
            FluidPropagator.propagateChangedPipe(level, pos, state);
        IBE.onRemove(state, level, pos, newState);
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return true;
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        if (!level.isClientSide && state != oldState)
            level.scheduleTick(pos, this, 1, TickPriority.HIGH);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos neighborPos,
                                   boolean isMoving) {
        DebugPackets.sendNeighborsUpdatePacket(level, pos);
        Direction d = FluidPropagator.validateNeighbourChange(state, level, pos, block, neighborPos, isMoving);
        if (d != null && d.getAxis() == state.getValue(FACING).getAxis())
            level.scheduleTick(pos, this, 1, TickPriority.HIGH);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        FluidPropagator.propagateChangedPipe(level, pos, state);
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    @Override
    public Class<ReliefValveBlockEntity> getBlockEntityClass() {
        return ReliefValveBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends ReliefValveBlockEntity> getBlockEntityType() {
        return Instruments.RELIEF_VALVE_BE.get();
    }
}
