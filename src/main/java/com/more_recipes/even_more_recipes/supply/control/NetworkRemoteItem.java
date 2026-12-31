package com.more_recipes.even_more_recipes.supply.control;

import com.more_recipes.even_more_recipes.network.monitor.NetworkMonitorBlockEntity;
import com.more_recipes.even_more_recipes.supply.NetworkBlockEntity;
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.List;
import java.util.UUID;

/** Tune it on a Stock Link or a control block, then use it anywhere: stock, reservations and orders of that network. */
public class NetworkRemoteItem extends Item {

    public NetworkRemoteItem(Properties properties) {
        super(properties);
    }

    public static UUID network(ItemStack stack) {
        return stack.get(ControlCentre.REMOTE_NETWORK.get());
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        UUID network = null;
        LogisticallyLinkedBehaviour link = BlockEntityBehaviour.get(level, context.getClickedPos(),
            LogisticallyLinkedBehaviour.TYPE);
        BlockEntity be = level.getBlockEntity(context.getClickedPos());
        if (link != null)
            network = link.freqId;
        else if (be instanceof NetworkBlockEntity tuned)
            network = tuned.network();
        else if (be instanceof NetworkMonitorBlockEntity monitor)
            network = monitor.network();
        if (network == null || player == null)
            return InteractionResult.PASS;
        if (!level.isClientSide && ControlPackets.mayUse(player, network)) {
            stack.set(ControlCentre.REMOTE_NETWORK.get(), network);
            player.displayClientMessage(Component.translatable("createevenmorerecipes.network_remote.tuned"), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        UUID network = network(stack);
        if (network == null) {
            if (!level.isClientSide)
                player.displayClientMessage(Component.translatable("createevenmorerecipes.network_remote.blank")
                    .withStyle(ChatFormatting.RED), true);
            return InteractionResultHolder.fail(stack);
        }
        if (player instanceof ServerPlayer server && ControlPackets.mayUse(player, network))
            ControlPackets.openStock(server, network, null);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(network(stack) == null ? "createevenmorerecipes.network_remote.blank"
            : "createevenmorerecipes.network_remote.tuned").withStyle(ChatFormatting.GRAY));
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return network(stack) != null;
    }
}
