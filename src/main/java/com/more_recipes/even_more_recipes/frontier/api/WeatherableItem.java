package com.more_recipes.even_more_recipes.frontier.api;

import org.jetbrains.annotations.Nullable;

import net.minecraft.world.item.ItemStack;

/**
 * An item whose stack can oxidise like copper (FR19 Copper Tools implement it). Shared Frontier API: FR8 Bulk Weathering
 * calls {@link #weathered} on every stack it processes before looking for a recipe, and FR16 Storm Collector calls
 * {@link #deoxidised} before looking for a charging recipe. Both return a NEW stack (the input is not changed), or
 * {@code null} when nothing changes (already fully oxidised / not oxidised at all / waxed).
 */
public interface WeatherableItem {

    /** One oxidation stage further, or null if it can't oxidise any more (or is waxed). */
    @Nullable ItemStack weathered(ItemStack stack);

    /** All oxidation removed, or null if it has none. */
    @Nullable ItemStack deoxidised(ItemStack stack);

    /** Convenience for callers: the weathered copy if the stack's item is weatherable, else null. */
    static @Nullable ItemStack tryWeather(ItemStack stack) {
        return stack.getItem() instanceof WeatherableItem w ? w.weathered(stack) : null;
    }

    /** Convenience for callers: the deoxidised copy if the stack's item is weatherable, else null. */
    static @Nullable ItemStack tryDeoxidise(ItemStack stack) {
        return stack.getItem() instanceof WeatherableItem w ? w.deoxidised(stack) : null;
    }
}
