package com.more_recipes.even_more_recipes.trolley;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** A rail part that holds an Order Ticket (what the click handling and the Freight Board use). */
public interface OrderSource {

    /** An unfinished part of an order: what is still missing and where it goes. */
    record OpenLine(ItemStack item, int count, String address) {

        Component describe() {
            return Component.translatable("createevenmorerecipes.trolley.order.open", count, item.getHoverName(),
                address.isEmpty() ? Component.translatable("createevenmorerecipes.logistics2.tube.no_address") : Component.literal(address));
        }
    }

    ItemStack ticket();

    /** Replaces the ticket (empty removes it). */
    void setTicket(ItemStack ticket);

    /** What it still waits for. */
    List<OpenLine> openLines();

    /** The goggle lines of the ticket. */
    static List<Component> describeTicket(ItemStack ticket) {
        List<Component> lines = new ArrayList<>();
        if (ticket.isEmpty()) {
            lines.add(Component.translatable("createevenmorerecipes.trolley.order.no_ticket").withStyle(ChatFormatting.DARK_GRAY));
            return lines;
        }
        TrolleyOrder order = OrderTicketItem.order(ticket);
        if (order.network().isEmpty())
            lines.add(Component.translatable("createevenmorerecipes.trolley.order_ticket.not_linked").withStyle(ChatFormatting.RED));
        for (TrolleyOrder.Line line : order.lines())
            lines.add(Component.translatable("createevenmorerecipes.trolley.order_ticket.line", line.count(), line.item().getHoverName())
                .withStyle(ChatFormatting.GRAY));
        String address = OrderTicketItem.address(ticket);
        if (!address.isEmpty())
            lines.add(Component.translatable("createevenmorerecipes.logistics2.tube.last", address).withStyle(ChatFormatting.AQUA));
        return lines;
    }
}
