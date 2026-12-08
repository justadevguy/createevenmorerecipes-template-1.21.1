package com.more_recipes.even_more_recipes.compat.jei;

import java.util.List;

import com.more_recipes.even_more_recipes.millworks.mills.MillMachines;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;

import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ItemLike;

/**
 * JEI side of Millworks stage M4 (Mills): the pug milling category, the four info pages
 * ({@code createevenmorerecipes.info.millworks.<id>}) and the catalysts on Create's milling, crushing, sandpaper
 * polishing and fan washing pages. The numbers in the info text are copied by hand from the Mills classes
 * ({@code EdgeRunnerMillBlockEntity}, {@code TumblerBlockEntity}, {@code PrintingPressBlockEntity}): update both together.
 */
final class MillworksMillsJEI {

    private MillworksMillsJEI() {}

    static void addCategories(List<CreateRecipeCategory<?>> categories) {
        categories.add(PugMillingCategory.create());
    }

    static void registerRecipes(IRecipeRegistration registration) {
        info(registration, MillMachines.EDGE_RUNNER.block().get(), "edge_runner_mill");
        info(registration, MillMachines.PUG_MILL.block().get(), "pug_mill");
        info(registration, MillMachines.TUMBLER.block().get(), "tumbler");
        info(registration, MillMachines.PRINTING_PRESS.get(), "printing_press");
    }

    private static void info(IRecipeRegistration registration, ItemLike item, String id) {
        registration.addItemStackInfo(new net.minecraft.world.item.ItemStack(item), Component.translatable(MillworksJEI.KEY + id));
    }

    static void registerCatalysts(IRecipeCatalystRegistration registration) {
        catalyst(registration, "milling", MillMachines.EDGE_RUNNER.block().get());
        catalyst(registration, "crushing", MillMachines.EDGE_RUNNER.block().get());
        catalyst(registration, "sandpaper_polishing", MillMachines.TUMBLER.block().get());
        catalyst(registration, "fan_washing", MillMachines.TUMBLER.block().get());
    }

    private static void catalyst(IRecipeCatalystRegistration registration, String page, ItemLike machine) {
        registration.getJeiHelpers().getRecipeType(ResourceLocation.fromNamespaceAndPath("create", page))
            .ifPresent(type -> registration.addRecipeCatalysts(type, machine));
    }
}
