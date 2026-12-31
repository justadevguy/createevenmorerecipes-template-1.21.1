package com.more_recipes.even_more_recipes.logistics2.gateway;

import java.util.UUID;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.Create;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBlockItem;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Network Gateway: tuned to its <i>home</i> network like a Stock Link item (click a Stock Link with it before placing).
 * Clicking it with an item tuned to another network (a Stock Link, a Stock Ticker, ...) sets its <i>remote</i>
 * network; an empty hand while sneaking unlinks it. Its home face (the left side as you look at its front) and remote
 * face (the right side) hold the two whitelists; see {@link NetworkGatewayBlockEntity}.
 */
public class NetworkGatewayBlock extends HorizontalDirectionalBlock implements IBE<NetworkGatewayBlockEntity>, IWrenchable {

    public static final MapCodec<NetworkGatewayBlock> CODEC = simpleCodec(NetworkGatewayBlock::new);
    /** Linked to two networks and not closed by redstone: the lamps glow. */
    public static final BooleanProperty ACTIVE = BooleanProperty.create("active");

    public NetworkGatewayBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(ACTIVE, false));
    }

    /** The home face (filter: what the home network may take) or the remote face. */
    public static Direction side(BlockState state, boolean home) {
        Direction facing = state.getValue(FACING);
        return home ? facing.getClockWise() : facing.getCounterClockWise();
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(FACING, ACTIVE));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        boolean tuned = stack.getItem() instanceof LogisticallyLinkedBlockItem && LogisticallyLinkedBlockItem.isTuned(stack);
        boolean unlink = stack.isEmpty() && player.isShiftKeyDown();
        if (!tuned && !unlink)
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (level.isClientSide)
            return ItemInteractionResult.SUCCESS;
        if (!(level.getBlockEntity(pos) instanceof NetworkGatewayBlockEntity gateway))
            return ItemInteractionResult.SUCCESS;
        if (!Create.LOGISTICS.mayInteract(gateway.home(), player)) {
            message(player, "createevenmorerecipes.network_gateway.protected", ChatFormatting.RED);
            return ItemInteractionResult.SUCCESS;
        }
        if (unlink) {
            gateway.setRemote(null);
            message(player, "createevenmorerecipes.network_gateway.unlinked", ChatFormatting.GOLD);
            return ItemInteractionResult.SUCCESS;
        }
        UUID network = LogisticallyLinkedBlockItem.networkFromStack(stack);
        if (network == null)
            return ItemInteractionResult.SUCCESS;
        if (network.equals(gateway.home())) {
            message(player, "createevenmorerecipes.network_gateway.same_network", ChatFormatting.RED);
            return ItemInteractionResult.SUCCESS;
        }
        if (!Create.LOGISTICS.mayInteract(network, player)) {
            message(player, "createevenmorerecipes.network_gateway.protected", ChatFormatting.RED);
            return ItemInteractionResult.SUCCESS;
        }
        gateway.setRemote(network);
        level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.8f, 1.2f);
        message(player, "createevenmorerecipes.network_gateway.linked", ChatFormatting.GREEN);
        return ItemInteractionResult.SUCCESS;
    }

    private static void message(Player player, String key, ChatFormatting colour) {
        player.displayClientMessage(Component.translatable(key).withStyle(colour), true);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbour, BlockPos from, boolean moving) {
        super.neighborChanged(state, level, pos, neighbour, from, moving);
        if (!level.isClientSide)
            withBlockEntityDo(level, pos, NetworkGatewayBlockEntity::neighbourChanged);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    /** Comparator: how much of its throughput the busier way used. */
    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return getBlockEntityOptional(level, pos).map(NetworkGatewayBlockEntity::comparatorOutput).orElse(0);
    }

    @Override
    public Class<NetworkGatewayBlockEntity> getBlockEntityClass() {
        return NetworkGatewayBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends NetworkGatewayBlockEntity> getBlockEntityType() {
        return LogisticsGateways.GATEWAY_BE.get();
    }
}
