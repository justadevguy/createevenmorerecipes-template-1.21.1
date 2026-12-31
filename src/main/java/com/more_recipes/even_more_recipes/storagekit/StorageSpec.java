package com.more_recipes.even_more_recipes.storagekit;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * A block that keeps items and may show them.
 *
 * @param slots  a multiple of 9 up to 54 with a window
 * @param limit  most items in a slot
 * @param window opens like a chest; without one a click puts the held item in and an empty hand takes the last one out
 * @param only   the one item, or "#tag", it takes; null: anything
 * @param look   where the items show
 * @param shown  columns and rows of shown items; 0 columns: none
 */
public record StorageSpec(int slots, int limit, boolean window, @Nullable String only, Look look, int columns, int rows) {

    /** CRATE: flat on the front. CASE, SHELF: standing inside. PLINTH: on top. */
    public enum Look { CRATE, CASE, SHELF, PLINTH }

    public boolean accepts(ItemStack stack) {
        if (only == null)
            return true;
        return only.startsWith("#") ? stack.is(TagKey.create(Registries.ITEM, ResourceLocation.parse(only.substring(1))))
            : BuiltInRegistries.ITEM.getKey(stack.getItem()).equals(ResourceLocation.parse(only));
    }

    public int places() {
        return columns * rows;
    }
}
