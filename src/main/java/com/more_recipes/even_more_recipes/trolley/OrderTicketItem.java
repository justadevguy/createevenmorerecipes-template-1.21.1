package com.more_recipes.even_more_recipes.trolley;

import java.util.List;

import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/**
 * The Order Ticket: what to order from a logistics network and where to send it. Sneak-use on a Stock Link, Stock Ticker
 * or other logistics block tunes it; use it with an item in the other hand to add that many of it; sneak-use in the air
 * clears the list. Its anvil name is the delivery address. An ordering block (Freight Requester, Stock Station, Restock
 * Station) takes it on a click and gives it back to an empty hand.
 */
public class OrderTicketItem extends Item {

    public OrderTicketItem(Properties properties) {
        super(properties);
    }

    public static TrolleyOrder order(ItemStack ticket) {
        return ticket.getOrDefault(Trolleys.ORDER, TrolleyOrder.EMPTY);
    }

    /** The delivery address: the ticket's anvil name, else "". */
    public static String address(ItemStack ticket) {
        return ticket.has(DataComponents.CUSTOM_NAME) ? ticket.getHoverName().getString().trim() : "";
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
        ItemStack ticket = context.getItemInHand();
        ticket.set(Trolleys.ORDER, order(ticket).tuned(link.freqId));
        player.displayClientMessage(Component.translatable("createevenmorerecipes.trolley.order_ticket.linked"), true);
        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack ticket = player.getItemInHand(hand);
        ItemStack other = player.getItemInHand(hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
        if (player.isShiftKeyDown()) {
            if (order(ticket).lines().isEmpty())
                return InteractionResultHolder.pass(ticket);
            ticket.set(Trolleys.ORDER, order(ticket).cleared());
            player.displayClientMessage(Component.translatable("createevenmorerecipes.trolley.order_ticket.cleared"), true);
            return InteractionResultHolder.sidedSuccess(ticket, level.isClientSide);
        }
        if (other.isEmpty() || other.getItem() instanceof OrderTicketItem) {
            player.displayClientMessage(Component.translatable("createevenmorerecipes.trolley.order_ticket.help"), true);
            return InteractionResultHolder.pass(ticket);
        }
        TrolleyOrder next = order(ticket).with(other, other.getCount());
        if (next == null) {
            player.displayClientMessage(Component.translatable("createevenmorerecipes.trolley.order_ticket.full",
                TrolleyOrder.MAX_LINES).withStyle(ChatFormatting.RED), true);
            return InteractionResultHolder.fail(ticket);
        }
        ticket.set(Trolleys.ORDER, next);
        player.displayClientMessage(Component.translatable("createevenmorerecipes.trolley.order_ticket.added",
            next.line(other).count(), other.getHoverName()), true);
        return InteractionResultHolder.sidedSuccess(ticket, level.isClientSide);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return order(stack).network().isPresent();
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        TrolleyOrder order = order(stack);
        tooltip.add(Component.translatable(order.network().isPresent() ? "createevenmorerecipes.trolley.order_ticket.linked"
            : "createevenmorerecipes.trolley.order_ticket.not_linked").withStyle(order.network().isPresent() ? ChatFormatting.GOLD : ChatFormatting.GRAY));
        for (TrolleyOrder.Line line : order.lines())
            tooltip.add(Component.translatable("createevenmorerecipes.trolley.order_ticket.line", line.count(),
                line.item().getHoverName()).withStyle(ChatFormatting.AQUA));
        if (order.lines().isEmpty())
            tooltip.add(Component.translatable("createevenmorerecipes.trolley.order_ticket.help").withStyle(ChatFormatting.DARK_GRAY));
    }
}
