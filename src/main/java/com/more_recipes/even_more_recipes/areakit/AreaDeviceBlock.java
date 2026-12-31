package com.more_recipes.even_more_recipes.areakit;

import java.util.function.Supplier;

import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/** Block of an {@link AreaDeviceBlockEntity}: its front turns to the player (sneak: away), its shaft, if it needs one, is at the back. */
public class AreaDeviceBlock extends DirectionalKineticBlock implements IBE<AreaDeviceBlockEntity> {

    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

    private final AreaDeviceSpec spec;
    private final boolean compressed;
    private final Supplier<BlockEntityType<AreaDeviceBlockEntity>> type;

    public AreaDeviceBlock(Properties properties, AreaDeviceSpec spec, boolean compressed, Supplier<BlockEntityType<AreaDeviceBlockEntity>> type) {
        super(properties);
        this.spec = spec;
        this.compressed = compressed;
        this.type = type;
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(POWERED, false));
    }

    public AreaDeviceSpec spec() {
        return spec;
    }

    public int factor() {
        return compressed ? AreaDeviceSpec.COMPRESSED_FACTOR : 1;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(POWERED));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction look = context.getNearestLookingDirection();
        boolean sneaking = context.getPlayer() != null && context.getPlayer().isShiftKeyDown();
        return defaultBlockState().setValue(FACING, sneaking ? look : look.getOpposite())
            .setValue(POWERED, context.getLevel().hasNeighborSignal(context.getClickedPos()));
    }

    @Override
    public boolean hasShaftTowards(LevelReader level, BlockPos pos, BlockState state, Direction face) {
        return spec.stress > 0 && face == state.getValue(FACING).getOpposite();
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return state.getValue(FACING).getAxis();
    }

    @Override
    protected boolean areStatesKineticallyEquivalent(BlockState oldState, BlockState newState) {
        return super.areStatesKineticallyEquivalent(oldState.setValue(POWERED, false), newState.setValue(POWERED, false));
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean moving) {
        super.neighborChanged(state, level, pos, block, fromPos, moving);
        if (level.isClientSide)
            return;
        boolean powered = level.hasNeighborSignal(pos);
        if (powered == state.getValue(POWERED))
            return;
        level.setBlock(pos, state.setValue(POWERED, powered), Block.UPDATE_CLIENTS);
        if (powered)
            withBlockEntityDo(level, pos, AreaDeviceBlockEntity::pulse);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return spec.fluid != null;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof AreaDeviceBlockEntity device ? device.signal() : 0;
    }

    @Override
    public Class<AreaDeviceBlockEntity> getBlockEntityClass() {
        return AreaDeviceBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends AreaDeviceBlockEntity> getBlockEntityType() {
        return type.get();
    }
}
