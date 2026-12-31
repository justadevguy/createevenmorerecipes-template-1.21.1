package com.more_recipes.even_more_recipes.compat.jei;

import java.util.List;

import com.more_recipes.even_more_recipes.hardware.HardwareRepairs;
import com.more_recipes.even_more_recipes.hardware.upgrade.MachineUpgradeItem;
import com.more_recipes.even_more_recipes.hardware.upgrade.MachineUpgrades;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;

import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.chat.Component;

/**
 * JEI pages of the Hardware update. {@link CreateEvenMoreRecipesJEI} calls each method once; every sub-system adds
 * ONE line to a method, so parallel stages only add lines.
 */
public final class HardwareJEI {

    private HardwareJEI() {}

    static void addCategories(List<CreateRecipeCategory<?>> categories) {
        // stage hooks: one line per sub-system (a category per recipe type)
        categories.add(CoilingCategory.create());
    }

    /** Info pages and extra recipes. */
    static void registerRecipes(IRecipeRegistration registration) {
        // stage hooks: one line per sub-system (info pages)
        // Repairs: the 20 Dies, Hobs and Meshes that a Trip Hammer on a Trip Anvil repairs with their part
        registration.addItemStackInfo(
            HardwareRepairs.all().keySet().stream().map(id -> new ItemStack(BuiltInRegistries.ITEM.get(id))).toList(),
            Component.translatable("createevenmorerecipes.info.hardware.repair"));
        CoilingCategory.registerInfo(registration);
        for (var gun : com.more_recipes.even_more_recipes.hardware.nailgun.NailGuns.tabItems()) {
            registration.addIngredientInfo(gun, mezz.jei.api.constants.VanillaTypes.ITEM_STACK,
                net.minecraft.network.chat.Component.translatable("createevenmorerecipes.info.hardware.nail_guns"));
        }
        MachineUpgrades.tabItems().forEach(upgrade -> registration.addItemStackInfo(upgrade, Component.translatable(
            "createevenmorerecipes.info.hardware.upgrade." + switch (((MachineUpgradeItem) upgrade.getItem()).kind()) {
                case BEARING -> "bearing";
                case GEARSET, SPECIAL -> "gearset";
                case LOADER -> "loader";
                case FLYWHEEL -> "flywheel";
                case SEAL -> "seal";
                case CRYSTAL -> "crystal";
                case SERVO -> "servo";
                case GOVERNOR -> "governor";
                case MOTOR -> "motor";
                case LENS -> "lens";
                case OILER -> "oiler";
                case MENDER -> "mender";
            })));
        com.more_recipes.even_more_recipes.quartz.tuning.TuningCrystals.tabItems().forEach(crystal ->
            registration.addItemStackInfo(crystal, Component.translatable("createevenmorerecipes.info.hardware.upgrade.crystal")));
        registration.addItemStackInfo(
            com.more_recipes.even_more_recipes.hardware.tools.HardwareTools.tabItems(),
            Component.translatable("createevenmorerecipes.info.hardware.tools"));
        registration.addItemStackInfo(
            com.more_recipes.even_more_recipes.hardware.wiring.HardwareWiring.tabItems(),
            Component.translatable("createevenmorerecipes.info.hardware.wiring"));
        registration.addItemStackInfo(
            com.more_recipes.even_more_recipes.hardware.kinetic.HardwareKinetic.tabItems(),
            Component.translatable("createevenmorerecipes.info.hardware.kinetic"));
    }

    /** Hardware machines as catalysts on Create's own pages. */
    static void registerCatalysts(IRecipeCatalystRegistration registration) {
        // stage hooks: one line per sub-system
    }
}
