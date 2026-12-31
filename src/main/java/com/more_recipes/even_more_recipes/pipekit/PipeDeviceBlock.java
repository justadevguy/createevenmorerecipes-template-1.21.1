package com.more_recipes.even_more_recipes.pipekit;

import java.util.function.Supplier;

import com.mojang.serialization.MapCodec;
import com.more_recipes.even_more_recipes.util.Rotations;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/** Block of a {@link PipeDeviceBlockEntity}: faces the way the fluid goes (sneak to turn it round). */
public class PipeDeviceBlock extends DirectionalBlock implements IBE<PipeDeviceBlockEntity>, IWrenchable {

    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

    private final PipeDeviceSpec spec;
    private final boolean compressed;
    private final Supplier<BlockEntityType<PipeDeviceBlockEntity>> type;

    public PipeDeviceBlock(Properties properties, PipeDeviceSpec spec, boolean compressed, Supplier<BlockEntityType<PipeDeviceBlockEntity>> type) {
        super(properties);
        this.spec = spec;
        this.compressed = compressed;
        this.type = type;
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(POWERED, false));
    }

    public PipeDeviceSpec spec() {
        return spec;
    }

    public int factor() {
        return compressed ? PipeDeviceSpec.COMPRESSED_FACTOR : 1;
    }

    @Override
    protected MapCodec<? extends DirectionalBlock> codec() {
        return simpleCodec(properties -> new PipeDeviceBlock(properties, spec, compressed, type));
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
        Direction look = context.getNearestLookingDirection();
        boolean sneaking = context.getPlayer() != null && context.getPlayer().isShiftKeyDown();
        return defaultBlockState().setValue(FACING, sneaking ? look.getOpposite() : look)
            .setValue(POWERED, context.getLevel().hasNeighborSignal(context.getClickedPos()));
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean moving) {
        if (level.isClientSide)
            return;
        boolean powered = level.hasNeighborSignal(pos);
        if (powered == state.getValue(POWERED))
            return;
        level.setBlock(pos, state.setValue(POWERED, powered), Block.UPDATE_CLIENTS);
        if (powered)
            withBlockEntityDo(level, pos, PipeDeviceBlockEntity::pulse);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof PipeDeviceBlockEntity device ? device.signal() : 0;
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
        IBE.onRemove(state, level, pos, newState);
    }

    @Override
    public Class<PipeDeviceBlockEntity> getBlockEntityClass() {
        return PipeDeviceBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends PipeDeviceBlockEntity> getBlockEntityType() {
        return type.get();
    }
}
