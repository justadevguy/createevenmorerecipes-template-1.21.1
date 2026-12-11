package com.more_recipes.even_more_recipes.compat.jei.steelworks;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.steelworks.SteelWorks;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

/**
 * JEI info pages for Steel Works.
 */
public final class SteelWorksJEI {
    private SteelWorksJEI() {}

    public static void registerRecipes(IRecipeRegistration registration) {
        info(registration, SteelWorks.STEEL_PRESSURE_VESSEL.get(), "steel_pressure_vessel");
        info(registration, SteelWorks.HEAT_TREATMENT_FURNACE.get(), "heat_treatment_furnace");
        info(registration, SteelWorks.ANNEALING_OVEN.get(), "annealing_oven");
        info(registration, SteelWorks.FUEL_CELL_STACK.get(), "fuel_cell_stack");
        info(registration, SteelWorks.HYDROGEN_BOILER.get(), "hydrogen_boiler");
        info(registration, SteelWorks.HYDRAULIC_PRESS.get(), "hydraulic_press");
        info(registration, SteelWorks.FIRE_SUPPRESSION_SPRINKLER.get(), "fire_suppression_sprinkler");
        info(registration, SteelWorks.ARC_WELDER.get(), "arc_welder");
        info(registration, SteelWorks.FLAMETHROWER.get(), "flamethrower");
    }

    private static void info(IRecipeRegistration registration, ItemLike item, String key) {
        registration.addIngredientInfo(
                new ItemStack(item),
                VanillaTypes.ITEM_STACK,
                Component.translatable(CreateEvenMoreRecipes.MODID + ".info.steelworks." + key)
        );
    }
}
