package com.more_recipes.even_more_recipes.compat.jei;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;

import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.resources.ResourceLocation;

/**
 * JEI pages of the Fabrication machines. {@link CreateEvenMoreRecipesJEI} calls each method once; every machine adds
 * ONE line to a method (its category class has a static {@code create()}), so parallel stages only add lines. Title
 * lang key: {@code createevenmorerecipes.recipe.<id>}.
 */
public final class FabricationJEI {

    private FabricationJEI() {}

    static void addCategories(List<CreateRecipeCategory<?>> categories) {
        // stage hooks: one line per machine (a category per recipe type)
        categories.add(StampingCategory.create());
        categories.add(HobbingCategory.create());
        categories.add(DieCastingCategory.create());
        categories.add(ExtrudingCategory.create());
        categories.add(SandCastingCategory.create());
        BitsBobsJEI.addCategories(categories);
        ComponentsJEI.addCategories(categories);
        categories.add(PartYieldsCategory.create()); // Part Yields: reads fabrication/yields.json, its recipes and catalysts come with it
    }

    /** Info pages and extra recipes. */
    static void registerRecipes(IRecipeRegistration registration) {
        // stage hooks: one line per machine (info pages; the Part Yields category in the last stage)
        StampingInfo.register(registration);
        HobberInfo.register(registration);
        DieCastingCategory.registerInfo(registration);
        registration.addItemStackInfo(com.more_recipes.even_more_recipes.fabrication.extruder.Extruders.EXTRUDER.stack(),
            net.minecraft.network.chat.Component.translatable("createevenmorerecipes.info.fabrication.extruder"));
        SandCastingCategory.registerInfo(registration);
        BitsBobsJEI.registerRecipes(registration);
        ComponentsJEI.registerRecipes(registration);
    }

    /** Fabrication machines as catalysts on Create's own pages. */
    static void registerCatalysts(IRecipeCatalystRegistration registration) {
        // stage hooks: one line per machine
    }

    static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, path);
    }
}
