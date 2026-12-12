package com.more_recipes.even_more_recipes.transport.vault;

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

/**
 * Sits on the face of a vault (or any inventory) and shows it to pipes, funnels and hoppers through one filter slot, in both
 * directions. As a comparator source it reports how full the vault is, or how much of the filtered item it holds.
 */
public class VaultInterfaceBlock extends Block implements IBE<VaultInterfaceBlockEntity>, IWrenchable {

    /** The side the inventory is on (the block points at it). */
    public static final DirectionProperty FACING = BlockStateProperties.FACING;

    public VaultInterfaceBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getClickedFace().getOpposite());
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

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return getBlockEntityOptional(level, pos).map(VaultInterfaceBlockEntity::comparatorSignal).orElse(0);
    }

    @Override
    public Class<VaultInterfaceBlockEntity> getBlockEntityClass() {
        return VaultInterfaceBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends VaultInterfaceBlockEntity> getBlockEntityType() {
        return Transport.VAULT_INTERFACE_BE.get();
    }
}
