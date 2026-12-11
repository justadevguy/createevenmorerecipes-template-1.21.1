package com.more_recipes.even_more_recipes.compat.jei;

import java.util.List;

import com.more_recipes.even_more_recipes.ironworks.cupola.CupolaMeltingRecipe;
import com.more_recipes.even_more_recipes.ironworks.cupola.Cupolas;
import com.more_recipes.even_more_recipes.ironworks.rolling.RollingMills;
import com.more_recipes.even_more_recipes.ironworks.rolling.RollingRecipe;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;

import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.world.item.ItemStack;

/**
 * JEI integration for Iron Works (Cupola Melting and Rolling).
 */
public final class IronWorksJEI {

    private IronWorksJEI() {}

    public static void registerCategories(IRecipeCategoryRegistration registration) {
        // Categories: cupola_melting, rolling
        var _cupola = Cupolas.CUPOLA_MELTING;
        var _rolling = RollingMills.ROLLING;
    }

    public static void registerRecipes(IRecipeRegistration registration) {}

    public static void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {}

    public static List<ItemStack> cupolaCatalysts() {
        return List.of(Cupolas.CUPOLA_FURNACE_ITEM.toStack());
    }

    public static List<ItemStack> rollingCatalysts() {
        return List.of(RollingMills.ROLLING_MILL.stack(), RollingMills.COMPRESSED_ROLLING_MILL.stack());
    }
}
