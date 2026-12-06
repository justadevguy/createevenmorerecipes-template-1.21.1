package com.more_recipes.even_more_recipes.compat.jei;

import com.more_recipes.even_more_recipes.nozzle.Nozzles;

import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/**
 * JEI for the Extension and Pressurized Nozzle: an info page each, and both as catalysts on every fan processing
 * category (Create's and this mod's). Numbers in the lang text (minimum range 3, hop limits 3 / 8) are copied by hand
 * from {@code NozzleTier}; update both together.
 */
final class NozzleInfo {

    private static final String KEY = "createevenmorerecipes.info.nozzle.";
    private static final String[] CREATE_FANS = {"fan_washing", "fan_smoking", "fan_blasting", "fan_haunting"};
    private static final String[] MOD_FANS = {"fan_sweetening", "fan_growing", "fan_sanding", "fan_melting",
        "fan_fluxing", "fan_drying", "fan_freezing"};

    static void register(IRecipeRegistration registration) {
        registration.addItemStackInfo(Nozzles.EXTENSION_NOZZLE_ITEM.toStack(), Component.translatable(KEY + "extension_nozzle"));
        registration.addItemStackInfo(Nozzles.PRESSURIZED_NOZZLE_ITEM.toStack(), Component.translatable(KEY + "pressurized_nozzle"));
    }

    static void registerCatalysts(IRecipeCatalystRegistration registration) {
        for (String page : CREATE_FANS)
            add(registration, "create", page);
        for (String page : MOD_FANS)
            add(registration, "createevenmorerecipes", page);
    }

    private static void add(IRecipeCatalystRegistration registration, String namespace, String page) {
        registration.getJeiHelpers().getRecipeType(ResourceLocation.fromNamespaceAndPath(namespace, page))
            .ifPresent(type -> registration.addRecipeCatalysts(type, Nozzles.EXTENSION_NOZZLE_ITEM.get(),
                Nozzles.PRESSURIZED_NOZZLE_ITEM.get()));
    }

    private NozzleInfo() {}
}
