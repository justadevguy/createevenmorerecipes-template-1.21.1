package com.more_recipes.even_more_recipes.logistics2.orders;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import javax.annotation.Nullable;

import com.more_recipes.even_more_recipes.logistics2.Logistics2;
import com.simibubi.create.content.logistics.BigItemStack;
import com.simibubi.create.content.logistics.packager.InventorySummary;
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBehaviour.RequestType;
import com.simibubi.create.content.logistics.packagerLink.LogisticsManager;
import com.simibubi.create.content.logistics.stockTicker.PackageOrderWithCrafts;
import com.simibubi.create.content.logistics.stockTicker.StockTickerBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

/** What the Order Slip, Order Reader and Order Remote share: encoding a slip, reading one and sending its order. */
public final class OrderSlips {

    /** How a send went. */
    public enum Result { SENT, SENT_PARTIAL, NOT_IN_STOCK, EMPTY }

    public static boolean isSlip(ItemStack stack) {
        return stack.is(Logistics2.ORDER_SLIP.get());
    }

    /** The saved order of a slip, or null for a blank one. */
    @Nullable
    public static OrderSlipData data(ItemStack stack) {
        OrderSlipData data = stack.get(Logistics2.ORDER_SLIP_DATA.get());
        return data == null || data.order().isEmpty() ? null : data;
    }

    /**
     * Encodes a Stock Ticker order onto the Order Slip in the player's main hand, as Create's {@code programRequester}
     * does for its requester. A stack of blank slips encodes one and returns the rest. Returns false (leaving it to
     * Create) for any other item.
     */
    public static boolean program(ServerPlayer player, StockTickerBlockEntity ticker, PackageOrderWithCrafts order, String address) {
        ItemStack held = player.getMainHandItem();
        if (!isSlip(held))
            return false;
        if (order.isEmpty()) {
            player.displayClientMessage(Component.translatable("message.createevenmorerecipes.order_slip.empty").withStyle(ChatFormatting.RED), true);
            return true;
        }
        ItemStack slip = held.getCount() > 1 ? held.split(1) : held;
        slip.set(Logistics2.ORDER_SLIP_DATA.get(), new OrderSlipData(order, address));
        if (slip != held)
            player.getInventory().placeItemBackInInventory(slip);
        player.setItemInHand(InteractionHand.MAIN_HAND, held);
        player.displayClientMessage(Component.translatable("message.createevenmorerecipes.order_slip.encoded", order.stacks().size())
            .withStyle(ChatFormatting.GOLD), true);
        return true;
    }

    /**
     * Sends a slip's order to a network as Create's own request would. With {@code allowPartial} an order the network
     * cannot fill completely is cut down to the stock (an order with recipes is all or nothing).
     */
    public static Result send(UUID network, OrderSlipData data, boolean allowPartial, RequestType type) {
        PackageOrderWithCrafts order = data.order();
        if (order.isEmpty())
            return Result.EMPTY;
        InventorySummary summary = LogisticsManager.getSummaryOfNetwork(network, true);
        List<BigItemStack> cut = new ArrayList<>();
        boolean missing = false;
        for (BigItemStack wanted : order.stacks()) {
            int have = com.more_recipes.even_more_recipes.supply.control.Reservations.free(network, wanted.stack,
                summary.getCountOf(wanted.stack));
            if (have >= wanted.count) {
                cut.add(new BigItemStack(wanted.stack, wanted.count));
                continue;
            }
            missing = true;
            if (have > 0)
                cut.add(new BigItemStack(wanted.stack, have));
        }
        if (missing && (!allowPartial || !order.orderedCrafts().isEmpty() || cut.isEmpty()))
            return Result.NOT_IN_STOCK;
        PackageOrderWithCrafts toSend = missing ? PackageOrderWithCrafts.simple(cut) : order;
        if (!LogisticsManager.broadcastPackageRequest(network, type, toSend, null, data.address()))
            return Result.NOT_IN_STOCK;
        return missing ? Result.SENT_PARTIAL : Result.SENT;
    }

    /** One line per ordered item (up to a few), then the address. */
    public static void addTooltip(OrderSlipData data, List<Component> tooltip) {
        List<BigItemStack> stacks = data.order().stacks();
        int shown = Math.min(stacks.size(), 5);
        for (int i = 0; i < shown; i++)
            tooltip.add(stacks.get(i).stack.getHoverName().copy().append(" x" + stacks.get(i).count).withStyle(ChatFormatting.GRAY));
        if (stacks.size() > shown)
            tooltip.add(Component.translatable("tooltip.createevenmorerecipes.order_slip.more", stacks.size() - shown).withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.translatable("tooltip.createevenmorerecipes.order_slip.address",
            data.address().isBlank() ? "-" : data.address()).withStyle(ChatFormatting.GOLD));
    }

    private OrderSlips() {}
}
