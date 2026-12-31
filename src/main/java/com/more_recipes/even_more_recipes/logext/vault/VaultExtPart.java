package com.more_recipes.even_more_recipes.logext.vault;

import net.minecraft.world.item.ItemStack;

/**
 * What {@link VaultExt} asks of anything attached to a vault: a {@link VaultExtBlockEntity} plate or the Compressed Hub's
 * stand-in. Every method has a neutral default (no effect).
 */
public interface VaultExtPart {

    /** A removed block entity is skipped; stand-ins are never removed on their own (the Hub detaches them). */
    default boolean isRemoved() {
        return false;
    }

    /** Slot size multiplier this part offers (1 = none). */
    default int stackMultiplier() {
        return 1;
    }

    default boolean isFilter() {
        return false;
    }

    default boolean filterAccepts(ItemStack stack) {
        return true;
    }

    /** Whether this part currently keeps items from being taken out. */
    default boolean locks() {
        return false;
    }

    /** 0 = nothing to do about a full vault; 1 and 2 run, in that order, when an insert finds no room for the stack. */
    default int overflowOrder() {
        return 0;
    }

    /** What is left of {@code rest} (an item the vault has no room for) after this part dealt with it. */
    default ItemStack overflow(ItemStack rest, boolean simulate) {
        return rest;
    }
}
