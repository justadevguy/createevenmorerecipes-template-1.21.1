package com.more_recipes.even_more_recipes.compat.jei;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.nature.bed.GrowingBeds;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;

import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.resources.ResourceLocation;

/**
 * JEI of the Nature update. {@code CreateEvenMoreRecipesJEI} calls the three hooks below with ONE line each; every stage
 * adds its own lines here. Title lang key: {@code createevenmorerecipes.recipe.<id>}.
 */
public final class NatureJEI {

    private NatureJEI() {}

    static void addCategories(List<CreateRecipeCategory<?>> categories) {
        categories.add(NatureBedCategory.create("cellar_growing", GrowingBeds.CELLAR_GROWING,
            GrowingBeds.CELLAR.block().get(), GrowingBeds.COMPRESSED_CELLAR.block().get(),
            com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines3b.MUSHROOM_CELLAR.block().get()));
        categories.add(NatureBedCategory.create("tank_growing", GrowingBeds.TANK_GROWING,
            GrowingBeds.TANK.block().get(), GrowingBeds.COMPRESSED_TANK.block().get(),
            com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines3b.KELP_TANK.block().get()));

        categories.add(NatureBedCategory.create("sawmilling", com.more_recipes.even_more_recipes.nature.timber.Sawmills.SAWMILLING,
            com.more_recipes.even_more_recipes.nature.timber.Sawmills.SAWMILL.block().get(),
            com.more_recipes.even_more_recipes.nature.timber.Sawmills.COMPRESSED_SAWMILL.block().get(),
            com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines.SAWMILL.block().get()));
    }

    /** Info pages (stage 6). */
    static void registerRecipes(IRecipeRegistration registration) {
        NatureInfo.register(registration);
    }

    /** Nature machines as catalysts on Create's own pages (none). */
    static void registerCatalysts(IRecipeCatalystRegistration registration) {}

    static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, path);
    }
}
