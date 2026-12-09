package com.more_recipes.even_more_recipes.compat.jei.fluids;

import java.util.List;

import com.more_recipes.even_more_recipes.fluids.pyrolysis.Pyrolysis;
import com.more_recipes.even_more_recipes.fluids.scrubber.Scrubbers;
import com.more_recipes.even_more_recipes.fluids.sulfur.SulfurBurners;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;

import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;

/** JEI of F4a (Cast Iron: Pyrolysis Retort, Sulfur Burner, Flue Gas Scrubber): the Pyrolysis page and two info pages. */
public final class CastIronAJEI {
    private static final String KEY = "createevenmorerecipes.info.fluids.";

    private CastIronAJEI() {}

    public static void addCategories(List<CreateRecipeCategory<?>> categories) {
        categories.add(PyrolysisCategory.create());
    }

    public static void register(IRecipeRegistration registration) {
        registration.addItemStackInfo(Pyrolysis.RETORT_ITEM.toStack(), Component.translatable(KEY + "pyrolysis_retort"));
        registration.addItemStackInfo(SulfurBurners.SULFUR_BURNER_ITEM.toStack(), Component.translatable(KEY + "sulfur_burner"));
        registration.addItemStackInfo(Scrubbers.SCRUBBER_ITEM.toStack(), Component.translatable(KEY + "flue_gas_scrubber"));
    }
}
