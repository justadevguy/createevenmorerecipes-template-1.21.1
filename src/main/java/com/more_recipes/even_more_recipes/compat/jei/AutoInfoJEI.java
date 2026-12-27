package com.more_recipes.even_more_recipes.compat.jei;

import net.minecraft.core.registries.BuiltInRegistries;
import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/**
 * Info pages without Java: a lang key {@code createevenmorerecipes.info.item.<item id>} is that item's JEI page. A
 * {@code compressed_} or {@code supercompressed_} item without its own key shows the page of the plain one.
 */
final class AutoInfoJEI {

    private static final String KEY = "createevenmorerecipes.info.item.";
    private static final String OTHER = "createevenmorerecipes.info.other.";

    private AutoInfoJEI() {}

    static void registerRecipes(IRecipeRegistration registration) {
        for (var item : CreateEvenMoreRecipes.ITEMS.getEntries()) {
            String key = page(item.getId().getPath());
            if (key != null)
                registration.addItemStackInfo(new ItemStack(item.get()), Component.translatable(key));
        }
        // Pages for items of other mods (treasure_table.py SPARES): info.other.<namespace>.<path>
        for (var item : BuiltInRegistries.ITEM) {
            var id = BuiltInRegistries.ITEM.getKey(item);
            String key = OTHER + id.getNamespace() + "." + id.getPath();
            if (I18n.exists(key))
                registration.addItemStackInfo(new ItemStack(item), Component.translatable(key));
        }
    }

    @Nullable
    private static String page(String id) {
        if (I18n.exists(KEY + id))
            return KEY + id;
        for (String tier : new String[] {"supercompressed_", "compressed_"})
            if (id.startsWith(tier) && I18n.exists(KEY + id.substring(tier.length())))
                return KEY + id.substring(tier.length());
        return null;
    }
}
