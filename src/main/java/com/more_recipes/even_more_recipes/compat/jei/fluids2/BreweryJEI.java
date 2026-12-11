package com.more_recipes.even_more_recipes.compat.jei.fluids2;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.fluids2.brewing.Brewing;
import com.more_recipes.even_more_recipes.fluids2.brewing.BrewingTiers;
import com.more_recipes.even_more_recipes.fluids2.carbonating.Carbonating;
import com.more_recipes.even_more_recipes.fluids2.juicing.Juicing;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;

import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/**
 * JEI of Fluid Expansion II stage X1a: the Brewing, Juicing and Carbonating categories and the info pages of the Brewing
 * Kettle (and its tiers), Juice Press and Carbonator. Hooked from {@code FluidExpansion2JEI}. Title lang keys:
 * {@code createevenmorerecipes.recipe.<id>}.
 */
public final class BreweryJEI {

    private BreweryJEI() {}

    public static void addCategories(List<CreateRecipeCategory<?>> categories) {
        categories.add(BrewingCategory.brewing());
        categories.add(JuicingCategory.create());
        categories.add(BrewingCategory.carbonating());
    }

    public static void register(IRecipeRegistration registration) {
        info(registration, Brewing.KETTLE_ITEM.toStack(), "brewing_kettle");
        info(registration, Brewing.COMPRESSED_KETTLE_ITEM.toStack(), "compressed_brewing_kettle");
        info(registration, BrewingTiers.PARALLEL.item().toStack(), "parallel_brewing_kettle");
        info(registration, BrewingTiers.ROUTED.item().toStack(), "routed_brewing_kettle");
        info(registration, Juicing.PRESS.stack(), "juice_press");
        info(registration, Juicing.COMPRESSED_PRESS.stack(), "compressed_juice_press");
        info(registration, Carbonating.CARBONATOR_ITEM.toStack(), "carbonator");
    }

    private static void info(IRecipeRegistration registration, ItemStack stack, String id) {
        registration.addItemStackInfo(stack, Component.translatable("createevenmorerecipes.info.fluids2." + id));
    }

    static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, path);
    }
}
