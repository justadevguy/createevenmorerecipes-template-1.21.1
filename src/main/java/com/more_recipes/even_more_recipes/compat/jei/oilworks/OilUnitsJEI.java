package com.more_recipes.even_more_recipes.compat.jei.oilworks;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.compat.jei.fluids.ChemCategory;
import com.more_recipes.even_more_recipes.fluids.steelb.ChemRecipe;
import com.more_recipes.even_more_recipes.oilworks.amine.AmineTreaters;
import com.more_recipes.even_more_recipes.oilworks.blending.BlendingTanks;
import com.more_recipes.even_more_recipes.oilworks.coker.Cokers;
import com.more_recipes.even_more_recipes.oilworks.desalter.Desalters;
import com.more_recipes.even_more_recipes.oilworks.fcc.CatalyticCrackers;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;

import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/**
 * JEI of the Oil Works process units (S1): the five recipe categories (machine + catalysts), and an info page per machine
 * (key {@code createevenmorerecipes.info.fluids.<machine id>}). Hooked from {@link OilWorksJEI} with one line per method.
 */
public final class OilUnitsJEI {

    private static final String INFO = "createevenmorerecipes.info.fluids.";

    private OilUnitsJEI() {}

    private static RecipeType<ChemRecipe> type(ChemRecipe.Kind kind) {
        return RecipeType.create(CreateEvenMoreRecipes.MODID, kind.id, ChemRecipe.class);
    }

    public static void addCategories(List<CreateRecipeCategory<?>> categories) {
        categories.add(ChemCategory.create(ChemRecipe.Kind.CATALYTIC_CRACKING, CatalyticCrackers.BLOCK.get()));
        categories.add(ChemCategory.create(ChemRecipe.Kind.DELAYED_COKING, Cokers.BLOCK.get()));
        categories.add(ChemCategory.create(ChemRecipe.Kind.DESALTING, Desalters.BLOCK.get()));
        categories.add(ChemCategory.create(ChemRecipe.Kind.AMINE_TREATING, AmineTreaters.BLOCK.get()));
        categories.add(ChemCategory.create(ChemRecipe.Kind.FUEL_BLENDING, BlendingTanks.BLOCK.get()));
    }

    public static void registerCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(CatalyticCrackers.COMPRESSED_ITEM.toStack(), type(ChemRecipe.Kind.CATALYTIC_CRACKING));
        registration.addRecipeCatalyst(CatalyticCrackers.PARALLEL.item().toStack(), type(ChemRecipe.Kind.CATALYTIC_CRACKING));
        registration.addRecipeCatalyst(CatalyticCrackers.ROUTED.item().toStack(), type(ChemRecipe.Kind.CATALYTIC_CRACKING));
        registration.addRecipeCatalyst(Cokers.COMPRESSED_ITEM.toStack(), type(ChemRecipe.Kind.DELAYED_COKING));
        registration.addRecipeCatalyst(Desalters.COMPRESSED_ITEM.toStack(), type(ChemRecipe.Kind.DESALTING));
        registration.addRecipeCatalyst(AmineTreaters.COMPRESSED_ITEM.toStack(), type(ChemRecipe.Kind.AMINE_TREATING));
        registration.addRecipeCatalyst(BlendingTanks.COMPRESSED_ITEM.toStack(), type(ChemRecipe.Kind.FUEL_BLENDING));
        registration.addRecipeCatalyst(BlendingTanks.PARALLEL.item().toStack(), type(ChemRecipe.Kind.FUEL_BLENDING));
        registration.addRecipeCatalyst(BlendingTanks.ROUTED.item().toStack(), type(ChemRecipe.Kind.FUEL_BLENDING));
    }

    public static void register(IRecipeRegistration registration) {
        info(registration, CatalyticCrackers.ITEM.toStack(), "fluid_catalytic_cracker");
        info(registration, CatalyticCrackers.COMPRESSED_ITEM.toStack(), "fluid_catalytic_cracker");
        info(registration, CatalyticCrackers.PARALLEL.item().toStack(), "fluid_catalytic_cracker");
        info(registration, CatalyticCrackers.ROUTED.item().toStack(), "fluid_catalytic_cracker");
        info(registration, Cokers.ITEM.toStack(), "delayed_coker");
        info(registration, Cokers.COMPRESSED_ITEM.toStack(), "delayed_coker");
        info(registration, Desalters.ITEM.toStack(), "desalter");
        info(registration, Desalters.COMPRESSED_ITEM.toStack(), "desalter");
        info(registration, AmineTreaters.ITEM.toStack(), "amine_treater");
        info(registration, AmineTreaters.COMPRESSED_ITEM.toStack(), "amine_treater");
        info(registration, BlendingTanks.ITEM.toStack(), "fuel_blending_tank");
        info(registration, BlendingTanks.COMPRESSED_ITEM.toStack(), "fuel_blending_tank");
        info(registration, BlendingTanks.PARALLEL.item().toStack(), "fuel_blending_tank");
        info(registration, BlendingTanks.ROUTED.item().toStack(), "fuel_blending_tank");
    }

    private static void info(IRecipeRegistration registration, ItemStack stack, String id) {
        registration.addItemStackInfo(stack, Component.translatable(INFO + id));
    }
}
