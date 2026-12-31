package com.more_recipes.even_more_recipes.compat.jei;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.lubrication.Lubrication;
import com.more_recipes.even_more_recipes.lubrication.LubricationFluids;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;

import mezz.jei.api.neoforge.NeoForgeTypes;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * JEI pages of the Lubrication update: the Machine Buffs category (all grades, Maintenance's too) and info pages (lang
 * {@code createevenmorerecipes.info.lubrication.<name>}). The numbers on the pages are copied by hand from
 * {@code Lubricant}, {@code Lubrications} and the oiler / can / lubricator classes: change both together.
 * {@link CreateEvenMoreRecipesJEI} calls each method once. The machines and cans are registered by other stages,
 * so their pages are looked up by id and skipped when the item is missing.
 */
public final class LubricationJEI {

    private static final String KEY = "createevenmorerecipes.info.lubrication.";

    private LubricationJEI() {}

    /** The Lubricants page became the Maintenance update's Machine Buffs page ({@link MachineBuffsCategory}). */
    static void addCategories(List<CreateRecipeCategory<?>> categories) {
        categories.add(MachineBuffsCategory.create());
    }

    /** Item ids of the lubrication machines and cans, which get info pages. */
    static final List<String> MACHINE_IDS = List.of("drip_oiler", "compressed_drip_oiler", "central_lubricator", "oil_can", "steel_oil_can");

    static java.util.Optional<net.minecraft.world.item.Item> optional(String path) {
        return net.minecraft.core.registries.BuiltInRegistries.ITEM.getOptional(id(path));
    }

    /** Info pages. */
    static void registerRecipes(IRecipeRegistration registration) {
        // Fluids have no bucket: the page is on the fluid itself.
        registration.addIngredientInfo(new FluidStack(LubricationFluids.SYNTHETIC_LUBRICANT.source().get(), 1000),
            NeoForgeTypes.FLUID_STACK, Component.translatable(KEY + "synthetic_lubricant"));
        registration.addIngredientInfo(new FluidStack(
            com.more_recipes.even_more_recipes.booster.BoosterFluids.PERFLUORO_OIL.source().get(), 1000),
            NeoForgeTypes.FLUID_STACK, Component.translatable(KEY + "perfluoro_oil"));
        registration.addIngredientInfo(new FluidStack(LubricationFluids.SPENT_OIL.source().get(), 1000),
            NeoForgeTypes.FLUID_STACK, Component.translatable(KEY + "spent_oil"));

        item(registration, "grease", new ItemStack(Lubrication.GREASE.get()));
        item(registration, "gear_grease", new ItemStack(Lubrication.GEAR_GREASE.get()));
        item(registration, "synthetic_grease", new ItemStack(Lubrication.SYNTHETIC_GREASE.get()));
        item(registration, "blazing_grease", new ItemStack(Lubrication.BLAZING_GREASE.get()));

        for (String id : MACHINE_IDS)
            optional(id).ifPresent(item -> item(registration, id, new ItemStack(item)));
    }

    private static void item(IRecipeRegistration registration, String name, ItemStack stack) {
        registration.addItemStackInfo(stack, Component.translatable(KEY + name));
    }

    static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, path);
    }
}
