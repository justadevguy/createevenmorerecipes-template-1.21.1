package com.more_recipes.even_more_recipes.transport.router;

import com.more_recipes.even_more_recipes.transport.Transport;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;

/** A Chute Splitter, Belt Splitter, Belt Merger, Item Buffer Tunnel or Overflow Funnel (see {@link RouterKind}). */
public class RouterBlock extends Block implements IBE<RouterBlockEntity>, IWrenchable {

    public static final DirectionProperty FACING = BlockStateProperties.FACING;

    public final RouterKind kind;

    public RouterBlock(Properties properties, RouterKind kind) {
        super(properties);
        this.kind = kind;
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction facing = kind == RouterKind.OVERFLOW ? context.getClickedFace() : context.getHorizontalDirection();
        if (!kind.directional())
            facing = Direction.NORTH;
        return defaultBlockState().setValue(FACING, facing);
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
        IBE.onRemove(state, level, pos, newState);
    }

    /** The server's "an item left through this face" event (id = the face), forwarded to the block entity to swing the flap. */
    @Override
    protected boolean triggerEvent(BlockState state, Level level, BlockPos pos, int id, int param) {
        var be = level.getBlockEntity(pos);
        return be != null && be.triggerEvent(id, param);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return kind == RouterKind.BUFFER;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return getBlockEntityOptional(level, pos).map(RouterBlockEntity::comparatorSignal).orElse(0);
    }

    @Override
    public Class<RouterBlockEntity> getBlockEntityClass() {
        return RouterBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends RouterBlockEntity> getBlockEntityType() {
        return Transport.ROUTER_BES.get(kind).get();
    }
}
