package com.more_recipes.even_more_recipes.compat.jei;

import java.util.List;

import com.more_recipes.even_more_recipes.millworks.kitchen.KitchenWorks;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;

import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;

/**
 * JEI of Millworks M3 Kitchen: the Pressure Cooking and Rendering categories, info pages of the Cooking Range, the
 * Pressure Cooker, the Rendering Vat, Tallow and Soap, and the Cooking Range as a catalyst of the vanilla smoking page.
 * The numbers in the info text are copied by hand from {@code CookingRangeBlockEntity} (100 ticks, x2 skillet, x2
 * superheat), {@code PressureCookerBlockEntity} and {@code RenderingVatBlockEntity}.
 */
final class MillworksKitchenJEI {

    private MillworksKitchenJEI() {}

    static void addCategories(List<CreateRecipeCategory<?>> categories) {
        categories.add(KitchenCategory.pressureCooking());
        categories.add(KitchenCategory.rendering());
    }

    static void registerRecipes(IRecipeRegistration registration) {
        registration.addItemStackInfo(KitchenWorks.COOKING_RANGE_ITEM.toStack(), Component.translatable(MillworksJEI.KEY + "cooking_range"));
        registration.addItemStackInfo(KitchenWorks.PRESSURE_COOKER.stack(), Component.translatable(MillworksJEI.KEY + "pressure_cooker"));
        registration.addItemStackInfo(KitchenWorks.RENDERING_VAT.stack(), Component.translatable(MillworksJEI.KEY + "rendering_vat"));
        registration.addItemStackInfo(KitchenWorks.TALLOW.toStack(), Component.translatable(MillworksJEI.KEY + "tallow"));
        registration.addItemStackInfo(KitchenWorks.SOAP.toStack(), Component.translatable(MillworksJEI.KEY + "soap"));
    }

    static void registerCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalysts(RecipeTypes.SMOKING, KitchenWorks.COOKING_RANGE_ITEM.get());
    }
}
