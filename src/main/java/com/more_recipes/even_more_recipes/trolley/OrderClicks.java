package com.more_recipes.even_more_recipes.trolley;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Putting an Order Ticket into an ordering block and taking it out again. */
final class OrderClicks {

    private OrderClicks() {}

    /** True when the click was handled (an Order Ticket into a block without one). */
    static boolean insert(Level level, BlockPos pos, ItemStack held) {
        if (!(held.getItem() instanceof OrderTicketItem) || !(level.getBlockEntity(pos) instanceof OrderSource source)
            || !source.ticket().isEmpty())
            return false;
        if (!level.isClientSide)
            source.setTicket(held.split(1));
        return true;
    }

    /** True when an empty hand took the ticket. */
    static boolean take(Level level, BlockPos pos, Player player) {
        if (!player.getMainHandItem().isEmpty() || !(level.getBlockEntity(pos) instanceof OrderSource source) || source.ticket().isEmpty())
            return false;
        if (!level.isClientSide) {
            ItemStack ticket = source.ticket();
            source.setTicket(ItemStack.EMPTY);
            player.getInventory().placeItemBackInInventory(ticket);
        }
        return true;
    }
}
