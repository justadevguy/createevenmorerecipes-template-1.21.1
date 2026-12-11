package com.more_recipes.even_more_recipes.compat.jei.fluids2;

import java.util.List;

import com.more_recipes.even_more_recipes.fluids2.beertap.BeverageTaps;
import com.more_recipes.even_more_recipes.fluids2.cask.Casks;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;

import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/**
 * JEI of Fluid Expansion II stage X1b: the Aging category (casks as catalysts) and the info pages of the Wooden Casks, the
 * Large Cask and the Beverage Tap. Hooked from {@code FluidExpansion2JEI}.
 */
public final class CellarJEI {

    private CellarJEI() {}

    public static void addCategories(List<CreateRecipeCategory<?>> categories) {
        categories.add(AgingCategory.create());
    }

    public static void register(IRecipeRegistration registration) {
        for (String wood : Casks.WOODS)
            info(registration, Casks.CASK_ITEMS.get(wood).toStack(), "cask");
        info(registration, Casks.LARGE_CASK_ITEM.toStack(), "large_cask");
        info(registration, BeverageTaps.BEVERAGE_TAP_ITEM.toStack(), "beverage_tap");
    }

    private static void info(IRecipeRegistration registration, ItemStack stack, String id) {
        registration.addItemStackInfo(stack, Component.translatable("createevenmorerecipes.info.fluids2." + id));
    }
}
