package com.more_recipes.even_more_recipes.compat.jei.industry2;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.industry2.castiron.decor.CastIronDecor;
import com.more_recipes.even_more_recipes.industry2.castiron.flare.CastIronFlares;
import com.more_recipes.even_more_recipes.industry2.castiron.heater.CastIronHeaters;
import com.more_recipes.even_more_recipes.industry2.castiron.potstill.PotStills;
import com.more_recipes.even_more_recipes.industry2.castiron.smelter.SmelterPots;
import com.more_recipes.even_more_recipes.industry2.castiron.sluice.Sluices;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;

import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

/** JEI categories, info pages and catalysts of Industry II holder B. */
public final class Industry2BJEI {

    private Industry2BJEI() {}

    public static void addCategories(List<CreateRecipeCategory<?>> categories) {
        categories.add(WashingCategory.create());
    }

    public static void registerRecipes(IRecipeRegistration registration) {
        info(registration, PotStills.POT_STILL_ITEM.get(), "cast_iron_pot_still");
        info(registration, CastIronHeaters.HEAT_EXCHANGER_ITEM.get(), "cast_iron_heat_exchanger");
        info(registration, SmelterPots.SMELTER_POT_ITEM.get(), "cast_iron_smelter_pot");
        info(registration, CastIronFlares.FLARE_STACK_ITEM.get(), "cast_iron_flare_stack");
        info(registration, CastIronDecor.SMOKESTACK_ITEM.get(), "cast_iron_smokestack");
        info(registration, CastIronDecor.GRATING_ITEM.get(), "cast_iron_decor");
        info(registration, CastIronDecor.CATWALK_ITEM.get(), "cast_iron_decor");
        info(registration, CastIronDecor.CATWALK_STAIRS_ITEM.get(), "cast_iron_decor");
        info(registration, CastIronDecor.RAILING_ITEM.get(), "cast_iron_decor");
        info(registration, CastIronDecor.LADDER_ITEM.get(), "cast_iron_decor");
        info(registration, Sluices.SLUICE_ITEM.get(), "sluice");
    }

    private static void info(IRecipeRegistration registration, ItemLike item, String id) {
        registration.addIngredientInfo(new ItemStack(item), VanillaTypes.ITEM_STACK,
            Component.translatable("jei.createevenmorerecipes.industry2." + id));
    }

    public static void registerCatalysts(IRecipeCatalystRegistration registration) {
        catalyst(registration, "distilling", PotStills.POT_STILL_ITEM.get());
        catalyst(registration, "crucible_smelting", SmelterPots.SMELTER_POT_ITEM.get());
    }

    private static void catalyst(IRecipeCatalystRegistration registration, String category, ItemLike catalyst) {
        registration.getJeiHelpers().getRecipeType(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, category))
            .ifPresent(type -> registration.addRecipeCatalysts(type, catalyst));
    }
}
