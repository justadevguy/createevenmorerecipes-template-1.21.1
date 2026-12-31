package com.more_recipes.even_more_recipes.infrastructure.instruments;

import org.jetbrains.annotations.Nullable;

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
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.ticks.TickPriority;

/**
 * An inline Steel pipe segment with a dial. It uses {@link BlockStateProperties#AXIS}, the property Create's straight pipe
 * behaviour tests, so Steel pipes and pumps connect to it like to any straight pipe. READING (0 to 8) is the needle.
 */
public class FlowMeterBlock extends Block implements IBE<FlowMeterBlockEntity>, IAxisPipe, TieredFluidBlock {

    public static final EnumProperty<Axis> AXIS = BlockStateProperties.AXIS;
    public static final IntegerProperty READING = PressureGaugeBlock.READING;

    private static final VoxelShape SHAPE_X = Shapes.or(Block.box(0, 3, 3, 16, 13, 13), Block.box(3, 12, 3, 13, 14, 13));
    private static final VoxelShape SHAPE_Y = Shapes.or(Block.box(3, 0, 3, 13, 16, 13), Block.box(3, 3, 2, 13, 13, 4));
    private static final VoxelShape SHAPE_Z = Shapes.or(Block.box(3, 3, 0, 13, 13, 16), Block.box(3, 12, 3, 13, 14, 13));

    public FlowMeterBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(AXIS, Axis.Z).setValue(READING, 0));
    }

    @Override
    public FluidTier tier() {
        return FluidTier.STEEL;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AXIS, READING);
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return Rotations.axis(state, AXIS, rotation);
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
        return defaultBlockState().setValue(AXIS, preferred != null ? preferred : context.getClickedFace().getAxis());
    }

    @Override
    public Axis getAxis(BlockState state) {
        return state.getValue(AXIS);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(AXIS)) {
            case X -> SHAPE_X;
            case Y -> SHAPE_Y;
            default -> SHAPE_Z;
        };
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
        if (d != null && d.getAxis() == state.getValue(AXIS))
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
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return getBlockEntityOptional(level, pos).map(FlowMeterBlockEntity::signal).orElse(0);
    }

    @Override
    public Class<FlowMeterBlockEntity> getBlockEntityClass() {
        return FlowMeterBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends FlowMeterBlockEntity> getBlockEntityType() {
        return Instruments.FLOW_METER_BE.get();
    }
}
