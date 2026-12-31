package com.more_recipes.even_more_recipes.trolley;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The rail parts that act on the trolleys passing through (one block class, a {@link ControlKind} each): Signal Block,
 * Rail Booster, Rail Brake, Trolley Detector, Fill Detector, Merge Gate, Cargo Detector, Line Monitor and Fluid Detector. They join rails like an Overhead Rail does. {@code POWERED} follows
 * redstone; {@code LIT} shows the part is acting (signal red, booster boosting, brake braking, detector pulsing).
 */
public class RailControlBlock extends RailPartBlock<RailControlBlockEntity> {

    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    private static final VoxelShape CORE = Block.box(3, 3, 3, 13, 13, 13);

    private final ControlKind kind;

    public RailControlBlock(Properties properties, ControlKind kind) {
        super(properties);
        this.kind = kind;
        registerDefaultState(defaultBlockState().setValue(POWERED, false).setValue(LIT, false));
    }

    public ControlKind kind() {
        return kind;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(POWERED, LIT);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = defaultBlockState().setValue(POWERED, context.getLevel().hasNeighborSignal(context.getClickedPos()));
        return withConnections(state, context.getLevel(), context.getClickedPos());
    }

    @Override
    protected VoxelShape coreShape(BlockState state) {
        return CORE;
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return kind == ControlKind.DETECTOR || kind == ControlKind.CARGO || kind == ControlKind.WEAR || kind == ControlKind.TRAIN_BOARD;
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return isSignalSource(state) && state.getValue(LIT) ? 15 : 0;
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return kind == ControlKind.SIGNAL || kind == ControlKind.FILL || kind == ControlKind.MERGE || kind == ControlKind.MONITOR
            || kind == ControlKind.FLUID || kind == ControlKind.WEAR || kind == ControlKind.DISPATCH
            || kind == ControlKind.TRAIN_SIGNAL || kind == ControlKind.TRAIN_BOARD;
    }

    /**
     * Signal Block and Merge Gate comparator: 15 while it holds a trolley. Fill Detector: how full the trolley that just
     * passed is (1 to 15; 0 when empty or none). Line Monitor: trolleys in flight against the line's limit (1 to 15; 0 when none).
     */
    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return getBlockEntityOptional(level, pos).map(control -> switch (kind) {
            case FILL, FLUID, WEAR, TRAIN_BOARD -> control.fillSignal();
            case MONITOR -> control.monitorSignal();
            case DISPATCH -> control.dispatchSignal();
            default -> control.holding() > 0 ? 15 : 0;
        }).orElse(0);
    }

    @Override
    public Class<RailControlBlockEntity> getBlockEntityClass() {
        return RailControlBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends RailControlBlockEntity> getBlockEntityType() {
        return Trolleys.CONTROL_BE.get();
    }
}
