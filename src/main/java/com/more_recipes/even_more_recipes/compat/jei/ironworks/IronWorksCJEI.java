package com.more_recipes.even_more_recipes.compat.jei.ironworks;

import java.util.List;

import com.more_recipes.even_more_recipes.ironworks.decor.IronWorksDecor;
import com.more_recipes.even_more_recipes.ironworks.mechanics.IronWorksMechanics;
import com.more_recipes.even_more_recipes.ironworks.tiers.IronWorksTiers;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;

import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/**
 * JEI info pages for Iron Works stages I10, I15, I16.
 */
public final class IronWorksCJEI {

    private IronWorksCJEI() {}

    public static void addCategories(List<CreateRecipeCategory<?>> categories) {
    }

    public static void registerRecipes(IRecipeRegistration registration) {
        registration.addIngredientInfo(new ItemStack(IronWorksMechanics.CAST_IRON_WELDER.get()),
            VanillaTypes.ITEM_STACK,
            Component.translatable("jei.createevenmorerecipes.ironworks.cast_iron_welder"));
        registration.addIngredientInfo(new ItemStack(IronWorksTiers.COMPRESSED_GLASS_TANK_FURNACE_ITEM.get()),
            VanillaTypes.ITEM_STACK,
            Component.translatable("jei.createevenmorerecipes.ironworks.compressed_glass_tank_furnace"));
        registration.addIngredientInfo(new ItemStack(IronWorksTiers.COMPRESSED_CONCRETE_MIXER_ITEM.get()),
            VanillaTypes.ITEM_STACK,
            Component.translatable("jei.createevenmorerecipes.ironworks.compressed_concrete_mixer"));
        registration.addIngredientInfo(new ItemStack(IronWorksDecor.NAPALM_SPRAYER_ITEM.get()),
            VanillaTypes.ITEM_STACK,
            Component.translatable("jei.createevenmorerecipes.ironworks.napalm_sprayer"));
        registration.addIngredientInfo(new ItemStack(IronWorksDecor.ACID_SPILL_TRAP_ITEM.get()),
            VanillaTypes.ITEM_STACK,
            Component.translatable("jei.createevenmorerecipes.ironworks.acid_spill_trap"));
    }

    public static void registerCatalysts(IRecipeCatalystRegistration registration) {
    }
}
