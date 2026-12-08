package com.more_recipes.even_more_recipes.fluids.tier;

import com.more_recipes.even_more_recipes.parallel.routing.RoutedMachine;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;

/** A block entity of a Parallel / Routed row of the Dip Tank or the Fermentation Vat (master or lane). */
public interface RowMachine extends RoutedMachine {

    /** A click with an item in hand (server side only). */
    ItemInteractionResult useItem(ItemStack stack, Player player, InteractionHand hand, BlockHitResult hit);

    /** A click with an empty hand (server side only). */
    InteractionResult useEmpty(Player player);

    /** Comparator signal, 0 to 15. */
    int comparator();
}
