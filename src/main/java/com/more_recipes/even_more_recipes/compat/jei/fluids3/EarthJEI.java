package com.more_recipes.even_more_recipes.compat.jei.fluids3;

import java.util.List;

import com.more_recipes.even_more_recipes.fluids3.earth.Earth;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;

import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** JEI of Earth Fluids and Exotic Chemistry: info pages of the machines (the Water Treatment Tower's recipes are Industry III frame recipes). */
public final class EarthJEI {
    private static final String KEY = "createevenmorerecipes.info.fluids3.";

    private EarthJEI() {}

    public static void addCategories(List<CreateRecipeCategory<?>> categories) {}

    public static void register(IRecipeRegistration registration) {
        info(registration, Earth.AQUIFER_WELL.stack(), "aquifer_well");
        info(registration, Earth.GEOTHERMAL_WELL.stack(), "geothermal_well");
        // chat 1, water machines: info pages are added with their items in the same call (see Water)
        com.more_recipes.even_more_recipes.fluids3.earth.Water.registerInfo((stack, id) -> info(registration, stack, id));
        // chat 2, Exotic Chemistry (its recipes are reacting / electrolyzing / polymerizing / frame recipes of other categories)
        com.more_recipes.even_more_recipes.fluids3.chem.Chem.registerInfo((stack, id) -> info(registration, stack, id));
        // chat 3, Power and Thermal
        com.more_recipes.even_more_recipes.fluids3.power.Power.registerInfo((stack, id) -> info(registration, stack, id));
        // chat 4, decor
        com.more_recipes.even_more_recipes.fluids3.decor.Fe3Decor.registerInfo((stack, id) -> info(registration, stack, id));
    }

    public static void registerCatalysts(IRecipeCatalystRegistration registration) {}

    private static void info(IRecipeRegistration registration, ItemStack stack, String id) {
        registration.addItemStackInfo(stack, Component.translatable(KEY + id));
    }
}
