package com.more_recipes.even_more_recipes.compat.jei;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.millworks.steam.SteamWorks;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;

import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ItemLike;

/**
 * JEI side of Millworks stage M1 Steam: info pages for the five blocks (numbers copied by hand from
 * {@code VerticalBoilerBlockEntity}, {@code SteamHammerBlockEntity} and {@code SteamTurbineBlockEntity}: update both
 * together) and the hammers as catalysts of Create's Pressing and of Hammering.
 */
final class MillworksSteamJEI {

    static void addCategories(List<CreateRecipeCategory<?>> categories) {}

    static void registerRecipes(IRecipeRegistration registration) {
        registration.addItemStackInfo(SteamWorks.VERTICAL_BOILER_ITEM.toStack(), Component.translatable(MillworksJEI.KEY + "vertical_boiler"));
        registration.addItemStackInfo(SteamWorks.STEAM_HAMMER_ITEM.toStack(), Component.translatable(MillworksJEI.KEY + "steam_hammer"));
        registration.addItemStackInfo(SteamWorks.COMPRESSED_STEAM_HAMMER_ITEM.toStack(),
            Component.translatable(MillworksJEI.KEY + "compressed_steam_hammer"));
        registration.addItemStackInfo(SteamWorks.STEAM_TURBINE_ITEM.toStack(), Component.translatable(MillworksJEI.KEY + "steam_turbine"));
        registration.addItemStackInfo(SteamWorks.COMPRESSED_STEAM_TURBINE_ITEM.toStack(),
            Component.translatable(MillworksJEI.KEY + "compressed_steam_turbine"));
    }

    static void registerCatalysts(IRecipeCatalystRegistration registration) {
        catalyst(registration, "create", "pressing", SteamWorks.STEAM_HAMMER.get());
        catalyst(registration, "create", "pressing", SteamWorks.COMPRESSED_STEAM_HAMMER.get());
        catalyst(registration, CreateEvenMoreRecipes.MODID, "hammering", SteamWorks.STEAM_HAMMER.get());
        catalyst(registration, CreateEvenMoreRecipes.MODID, "hammering", SteamWorks.COMPRESSED_STEAM_HAMMER.get());
    }

    private static void catalyst(IRecipeCatalystRegistration registration, String namespace, String category, ItemLike catalyst) {
        registration.getJeiHelpers().getRecipeType(ResourceLocation.fromNamespaceAndPath(namespace, category))
            .ifPresent(type -> registration.addRecipeCatalysts(type, catalyst));
    }

    private MillworksSteamJEI() {}
}
