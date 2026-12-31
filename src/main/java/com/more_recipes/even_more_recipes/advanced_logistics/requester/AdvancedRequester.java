package com.more_recipes.even_more_recipes.advanced_logistics.requester;

import com.more_recipes.even_more_recipes.logistics2.orders.OrderSlips;
import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.advanced_logistics.AdvancedLogistics;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.logistics.redstoneRequester.AutoRequestData;
import com.simibubi.create.content.logistics.stockTicker.PackageOrderWithCrafts;
import com.simibubi.create.content.logistics.stockTicker.StockTickerBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * Advanced Redstone Requester: holds {@link #ORDERS} orders; the strength of the redstone signal picks which one is
 * sent (1-7 pick orders 1-7, 8-15 pick order 8).
 * <ul>
 *   <li>Encoding: holding the requester in a Stock Ticker's request screen appends the order to the item's
 *   {@code advanced_request_orders} list ({@code RedstoneRequesterBlockMixin} on Create's {@code programRequester};
 *   {@code StockKeeperRequestScreenMixin} turns on the screen's encode mode for our item). Placing the requester
 *   copies the list into its slots.</li>
 *   <li>Editing: the value box on top picks which order Create's own requester screen edits. Create's public order
 *   fields always hold that order; the block entity swaps them in and out of its slots.</li>
 * </ul>
 */
public final class AdvancedRequester {

    public static final int ORDERS = 8;

    /** The order a signal of this strength sends (0-based). */
    public static int orderFor(int strength) {
        return Math.max(0, Math.min(strength, ORDERS) - 1);
    }

    /** Create's "is this a Redstone Requester item" check, also accepting ours (and the Order Slip, which is encoded the same way). */
    public static boolean isRequesterItem(Object entry, ItemStack stack, boolean original) {
        return original || entry == AllBlocks.REDSTONE_REQUESTER
            && (stack.is(AdvancedLogistics.ADVANCED_REDSTONE_REQUESTER_ITEM.get()) || OrderSlips.isSlip(stack));
    }

    /**
     * Encodes a Stock Ticker order onto an Advanced Redstone Requester in the player's main hand, as Create's
     * {@code programRequester} does for its own requester. Returns false (leaving it to Create) for any other item.
     */
    public static boolean program(ServerPlayer player, StockTickerBlockEntity ticker, PackageOrderWithCrafts order, String address) {
        ItemStack stack = player.getMainHandItem();
        if (!stack.is(AdvancedLogistics.ADVANCED_REDSTONE_REQUESTER_ITEM.get()))
            return false;

        List<AutoRequestData> orders = new ArrayList<>(stack.getOrDefault(AdvancedLogistics.REQUEST_ORDERS.get(), List.of()));
        if (orders.size() >= ORDERS) {
            player.displayClientMessage(Component.translatable("message.createevenmorerecipes.advanced_requester.full", ORDERS)
                .withStyle(ChatFormatting.RED), true);
            return true;
        }
        // Like Create: the ticker's absolute position, made relative to the requester when it is placed.
        String dimension = player.level().dimension().location().toString();
        orders.add(new AutoRequestData(order, address, ticker.getBlockPos(), dimension, false));
        stack.set(AdvancedLogistics.REQUEST_ORDERS.get(), List.copyOf(orders));

        // Tune it to the ticker's network. The block entity type must be ours, or placing it would ignore the data.
        CompoundTag beTag = stack.getOrDefault(DataComponents.BLOCK_ENTITY_DATA, CustomData.EMPTY).copyTag();
        beTag.putUUID("Freq", ticker.behaviour.freqId);
        BlockEntity.addEntityType(beTag, AdvancedLogistics.ADVANCED_REDSTONE_REQUESTER_BE.get());
        stack.set(DataComponents.BLOCK_ENTITY_DATA, CustomData.of(beTag));

        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        player.displayClientMessage(Component.translatable("message.createevenmorerecipes.advanced_requester.encoded",
            orders.size(), ORDERS), true);
        return true;
    }

    private AdvancedRequester() {}
}
