package com.more_recipes.even_more_recipes.logext.link;

import net.minecraft.world.item.ItemStack;

/**
 * What {@link LinkExt} asks of anything attached to a Stock Link: a {@link LinkExtBlockEntity} plate or the Compressed Hub's
 * stand-in. Every method has a neutral default (no effect).
 */
public interface LinkExtPart {

    /** True while this part keeps the link shut (Link Gate, Compressed Hub). */
    default boolean closes() {
        return false;
    }

    default boolean isItemFilter() {
        return false;
    }

    default boolean filterAccepts(ItemStack stack) {
        return true;
    }

    default boolean isAddressFilter() {
        return false;
    }

    default boolean addressAllows(String address) {
        return true;
    }

    /** Items of every kind this part keeps back from requests. */
    default int reserve() {
        return 0;
    }

    /** Items this part still lets the link send in the current minute. */
    default int quotaLeft() {
        return Integer.MAX_VALUE;
    }

    /** The link answered a request with {@code count} of {@code stack}. */
    default void sent(ItemStack stack, int count) {}
}
