package com.more_recipes.even_more_recipes.network.monitor;

import com.mojang.serialization.MapCodec;
import com.more_recipes.even_more_recipes.network.NetworkTier;
import com.simibubi.create.AllShapes;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import com.more_recipes.even_more_recipes.supply.control.ControlPackets;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Network Monitor: a desk tuned to a logistics network (like a Factory Gauge, by clicking a Stock Link with the item).
 * A Display Link on it shows the network's Production Ports, orders on the way, or a summary
 * ({@link NetworkMonitorDisplaySource}).
 */
public class NetworkMonitorBlock extends HorizontalDirectionalBlock implements IBE<NetworkMonitorBlockEntity> {

    public static final MapCodec<NetworkMonitorBlock> CODEC = simpleCodec(NetworkMonitorBlock::new);

    public NetworkMonitorBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, net.minecraft.core.Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(FACING));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return AllShapes.STOCK_TICKER;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        if (player instanceof ServerPlayer server && level.getBlockEntity(pos) instanceof NetworkMonitorBlockEntity monitor
            && ControlPackets.mayUse(player, monitor.network()))
            ControlPackets.openStock(server, monitor.network(), monitor);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public Class<NetworkMonitorBlockEntity> getBlockEntityClass() {
        return NetworkMonitorBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends NetworkMonitorBlockEntity> getBlockEntityType() {
        return NetworkTier.NETWORK_MONITOR_BE.get();
    }
}
