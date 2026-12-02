package com.more_recipes.even_more_recipes.compat.jei;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ItemLike;

/** Lists our machines on Create's JEI pages for the recipes they also handle. */
@JeiPlugin
public class CreateEvenMoreRecipesJEI implements IModPlugin {

    private static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "jei_plugin");

    @Override
    public ResourceLocation getPluginUid() {
        return ID;
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        addCatalyst(registration, "spout_filling", CreateEvenMoreRecipes.COMPRESSED_SPOUT.get());
        addCatalyst(registration, "draining", CreateEvenMoreRecipes.COMPRESSED_ITEM_DRAIN.get());
    }

    /** Create's JEI categories are named create:<name>; skipped if Create ever renames one. */
    private static void addCatalyst(IRecipeCatalystRegistration registration, String createCategory, ItemLike catalyst) {
        registration.getJeiHelpers()
            .getRecipeType(ResourceLocation.fromNamespaceAndPath("create", createCategory))
            .ifPresent(type -> registration.addRecipeCatalysts(type, catalyst));
    }
}
