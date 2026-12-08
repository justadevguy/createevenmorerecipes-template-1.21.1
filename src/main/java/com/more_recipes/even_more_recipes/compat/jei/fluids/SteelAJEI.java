package com.more_recipes.even_more_recipes.compat.jei.fluids;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.fluids.ExpansionItems;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;

import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/**
 * JEI of Fluid Expansion stage F5a: the Reacting and Electrolyzing categories and the Chemical Mechanism info page.
 * Hooked from {@code FluidExpansionJEI}. Title lang keys: {@code createevenmorerecipes.recipe.<id>}.
 */
public final class SteelAJEI {

    private SteelAJEI() {}

    public static void addCategories(List<CreateRecipeCategory<?>> categories) {
        categories.add(ReactingCategory.create());
        categories.add(ElectrolyzingCategory.create());
    }

    public static void register(IRecipeRegistration registration) {
        registration.addItemStackInfo(ExpansionItems.CHEMICAL_MECHANISM.toStack(),
            Component.translatable("createevenmorerecipes.info.fluids.chemical_mechanism"));
        registration.addItemStackInfo(ExpansionItems.COPPER_ELECTRODE.toStack(),
            Component.translatable("createevenmorerecipes.info.fluids.copper_electrode"));
        registration.addItemStackInfo(ExpansionItems.ZEOLITE_CATALYST.toStack(),
            Component.translatable("createevenmorerecipes.info.fluids.zeolite_catalyst"));
    }

    static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, path);
    }
}
