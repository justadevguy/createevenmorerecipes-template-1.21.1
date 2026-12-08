package com.more_recipes.even_more_recipes.compat.jei.fluids;

import java.util.List;

import com.more_recipes.even_more_recipes.fluids.cooling_tower.CoolingTowers;
import com.more_recipes.even_more_recipes.fluids.cracker.SteamCrackers;
import com.more_recipes.even_more_recipes.fluids.hydrotreater.Hydrotreaters;
import com.more_recipes.even_more_recipes.fluids.polymerizer.Polymerizers;
import com.more_recipes.even_more_recipes.fluids.prilling.PrillingTowers;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemRecipe;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;

import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** JEI of Fluid Expansion F5b: the Hydrotreating, Steam Cracking, Polymerizing and Prilling pages and the info pages of the five machines. */
public final class SteelBJEI {

    private static final String KEY = "createevenmorerecipes.info.steelb.";

    private SteelBJEI() {}

    public static void addCategories(List<CreateRecipeCategory<?>> categories) {
        categories.add(ChemCategory.create(ChemRecipe.Kind.HYDROTREATING, Hydrotreaters.HYDROTREATER.get()));
        categories.add(ChemCategory.create(ChemRecipe.Kind.STEAM_CRACKING, SteamCrackers.CRACKER.get()));
        categories.add(ChemCategory.create(ChemRecipe.Kind.POLYMERIZING, Polymerizers.POLYMERIZER.get()));
        categories.add(ChemCategory.create(ChemRecipe.Kind.PRILLING, PrillingTowers.BASE.get()));
    }

    public static void register(IRecipeRegistration registration) {
        info(registration, Hydrotreaters.ITEM.toStack(), "hydrotreater");
        info(registration, SteamCrackers.ITEM.toStack(), "steam_cracker");
        info(registration, Polymerizers.ITEM.toStack(), "polymerizer");
        info(registration, PrillingTowers.BASE_ITEM.toStack(), "prilling_tower");
        info(registration, PrillingTowers.SEGMENT_ITEM.toStack(), "prilling_tower");
        info(registration, CoolingTowers.BASE_ITEM.toStack(), "cooling_tower");
        info(registration, CoolingTowers.SEGMENT_ITEM.toStack(), "cooling_tower");
    }

    private static void info(IRecipeRegistration registration, ItemStack stack, String id) {
        registration.addItemStackInfo(stack, Component.translatable(KEY + id));
    }
}
