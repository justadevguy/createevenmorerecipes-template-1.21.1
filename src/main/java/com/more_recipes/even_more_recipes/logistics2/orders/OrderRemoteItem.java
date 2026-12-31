package com.more_recipes.even_more_recipes.logistics2.orders;

import java.util.List;
import java.util.UUID;

import javax.annotation.Nullable;

import com.more_recipes.even_more_recipes.logistics2.Logistics2;
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBehaviour;
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBehaviour.RequestType;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/**
 * A handheld that orders Order Slips from a logistics network, anywhere, any dimension: use sends the next slip of its
 * bank of {@link OrderBankMenu#SLOTS} and moves on to the one after; sneak-use opens the bank; sneak-use on a Stock
 * Link, Stock Ticker or any other logistics block tunes it. The order is sent as a player's request (partial if the
 * network is short).
 */
public class OrderRemoteItem extends Item {

    public OrderRemoteItem(Properties properties) {
        super(properties);
    }

    @Nullable
    public static UUID network(ItemStack remote) {
        return remote.get(Logistics2.ORDER_REMOTE_NETWORK.get());
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null || !player.isShiftKeyDown())
            return InteractionResult.PASS;
        Level level = context.getLevel();
        LogisticallyLinkedBehaviour link = BlockEntityBehaviour.get(level, context.getClickedPos(), LogisticallyLinkedBehaviour.TYPE);
        if (link == null || link.freqId == null)
            return InteractionResult.PASS;
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        if (!link.mayInteractMessage(player))
            return InteractionResult.SUCCESS;
        context.getItemInHand().set(Logistics2.ORDER_REMOTE_NETWORK.get(), link.freqId);
        player.displayClientMessage(Component.translatable("message.createevenmorerecipes.order_remote.linked"), true);
        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide || !(player instanceof ServerPlayer serverPlayer))
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        if (player.isShiftKeyDown()) {
            serverPlayer.openMenu(new SimpleMenuProvider((id, inventory, p) -> new OrderBankMenu(id, inventory, stack),
                Component.translatable("item.createevenmorerecipes.order_remote")));
            return InteractionResultHolder.sidedSuccess(stack, false);
        }
        send(serverPlayer, stack);
        return InteractionResultHolder.sidedSuccess(stack, false);
    }

    private void send(ServerPlayer player, ItemStack remote) {
        UUID network = network(remote);
        if (network == null) {
            player.displayClientMessage(Component.translatable("message.createevenmorerecipes.order_remote.not_linked").withStyle(ChatFormatting.RED), true);
            return;
        }
        ItemContainerContents bank = remote.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
        int start = Math.floorMod(remote.getOrDefault(Logistics2.ORDER_REMOTE_SELECTED.get(), 0), OrderBankMenu.SLOTS);
        for (int step = 0; step < OrderBankMenu.SLOTS; step++) {
            int slot = (start + step) % OrderBankMenu.SLOTS;
            OrderSlipData data = slot < bank.getSlots() ? OrderSlips.data(bank.getStackInSlot(slot)) : null;
            if (data == null)
                continue;
            remote.set(Logistics2.ORDER_REMOTE_SELECTED.get(), (slot + 1) % OrderBankMenu.SLOTS);
            player.getCooldowns().addCooldown(this, 10);
            OrderSlips.Result result = OrderSlips.send(network, data, true, RequestType.PLAYER);
            boolean ok = result == OrderSlips.Result.SENT || result == OrderSlips.Result.SENT_PARTIAL;
            player.displayClientMessage(Component.translatable("message.createevenmorerecipes.order_remote." + result.name().toLowerCase(), slot + 1)
                .withStyle(ok ? ChatFormatting.GOLD : ChatFormatting.RED), true);
            return;
        }
        player.displayClientMessage(Component.translatable("message.createevenmorerecipes.order_remote.empty").withStyle(ChatFormatting.RED), true);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return network(stack) != null;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        boolean linked = network(stack) != null;
        tooltip.add(Component.translatable(linked ? "tooltip.createevenmorerecipes.order_remote.linked"
            : "tooltip.createevenmorerecipes.order_remote.not_linked").withStyle(linked ? ChatFormatting.GOLD : ChatFormatting.GRAY));
        ItemContainerContents bank = stack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
        int slips = 0;
        for (int i = 0; i < bank.getSlots(); i++)
            if (OrderSlips.data(bank.getStackInSlot(i)) != null)
                slips++;
        tooltip.add(Component.translatable("tooltip.createevenmorerecipes.order_remote.slips", slips, OrderBankMenu.SLOTS).withStyle(ChatFormatting.GRAY));
    }
}
