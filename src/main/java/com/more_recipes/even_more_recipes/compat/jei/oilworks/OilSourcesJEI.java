package com.more_recipes.even_more_recipes.compat.jei.oilworks;

import com.more_recipes.even_more_recipes.oilworks.sources.OilSources;

import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** JEI info pages of Oil Works S2: Gas Wellhead, Tar Sand, the Offshore Platform parts, Oil Boom and Oil Skimmer. */
public final class OilSourcesJEI {
    private static final String KEY = "createevenmorerecipes.info.oilworks.";

    private OilSourcesJEI() {}

    public static void register(IRecipeRegistration registration) {
        info(registration, OilSources.GAS_WELLHEAD.stack(), "gas_wellhead");
        info(registration, OilSources.OFFSHORE_WELLHEAD.stack(), "offshore_wellhead");
        info(registration, new ItemStack(OilSources.TAR_SAND_ITEM.get()), "tar_sand");
        info(registration, new ItemStack(OilSources.PLATFORM_RISER_ITEM.get()), "platform_riser");
        info(registration, new ItemStack(OilSources.PLATFORM_DECK_ITEM.get()), "platform_deck");
        info(registration, new ItemStack(OilSources.OIL_BOOM_ITEM.get()), "oil_boom");
        info(registration, new ItemStack(OilSources.OIL_SKIMMER_ITEM.get()), "oil_skimmer");
    }

    private static void info(IRecipeRegistration registration, ItemStack stack, String id) {
        registration.addItemStackInfo(stack, Component.translatable(KEY + id));
    }
}
