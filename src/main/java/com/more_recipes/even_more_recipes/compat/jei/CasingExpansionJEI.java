package com.more_recipes.even_more_recipes.compat.jei;

import java.util.List;

import com.more_recipes.even_more_recipes.casing_expansion.CasingExpansion;
import com.more_recipes.even_more_recipes.casing_expansion.CasingTier;
import com.more_recipes.even_more_recipes.casing_expansion.machine.SteelTubeLauncherBlock;
import com.more_recipes.even_more_recipes.casing_expansion.machine.TitaniumCryoVaultBlock;

import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

/** JEI info pages for the Casing Expansion update. Numbers read directly from {@link CasingTier}. */
final class CasingExpansionJEI {

    static void registerRecipes(IRecipeRegistration registration) {
        info(registration, CasingExpansion.HEAVY_MECHANISM.get(), "createevenmorerecipes.jei.casing_expansion.heavy_mechanism");
        info(registration, CasingExpansion.STRUCTURAL_MECHANISM.get(), "createevenmorerecipes.jei.casing_expansion.structural_mechanism");
        info(registration, CasingExpansion.AERO_MECHANISM.get(), "createevenmorerecipes.jei.casing_expansion.aero_mechanism");

        info(registration, CasingExpansion.CAST_IRON_CHAIN_CONVEYOR.get(), "createevenmorerecipes.jei.casing_expansion.chain_conveyor",
            CasingTier.CAST_IRON.displayName, CasingTier.CAST_IRON.chainRange, CasingTier.CAST_IRON.chainSpeedMultiplier, CasingTier.CAST_IRON.maxConnections);
        info(registration, CasingExpansion.STEEL_CHAIN_CONVEYOR.get(), "createevenmorerecipes.jei.casing_expansion.chain_conveyor",
            CasingTier.STEEL.displayName, CasingTier.STEEL.chainRange, CasingTier.STEEL.chainSpeedMultiplier, CasingTier.STEEL.maxConnections);
        info(registration, CasingExpansion.TITANIUM_CHAIN_CONVEYOR.get(), "createevenmorerecipes.jei.casing_expansion.chain_conveyor",
            CasingTier.TITANIUM.displayName, CasingTier.TITANIUM.chainRange, CasingTier.TITANIUM.chainSpeedMultiplier, CasingTier.TITANIUM.maxConnections);

        info(registration, CasingExpansion.CAST_IRON_FACTORY_GAUGE.get(), "createevenmorerecipes.jei.casing_expansion.factory_gauge",
            CasingTier.CAST_IRON.displayName, CasingTier.CAST_IRON.gaugeMaxInputs, CasingTier.CAST_IRON.gaugeRange, CasingTier.CAST_IRON.gaugeRequestInterval, CasingTier.CAST_IRON.gaugeMaxCrafts, CasingTier.CAST_IRON.gaugeRestockStacks);
        info(registration, CasingExpansion.STEEL_FACTORY_GAUGE.get(), "createevenmorerecipes.jei.casing_expansion.factory_gauge",
            CasingTier.STEEL.displayName, CasingTier.STEEL.gaugeMaxInputs, CasingTier.STEEL.gaugeRange, CasingTier.STEEL.gaugeRequestInterval, CasingTier.STEEL.gaugeMaxCrafts, CasingTier.STEEL.gaugeRestockStacks);
        info(registration, CasingExpansion.TITANIUM_FACTORY_GAUGE.get(), "createevenmorerecipes.jei.casing_expansion.factory_gauge",
            CasingTier.TITANIUM.displayName, CasingTier.TITANIUM.gaugeMaxInputs, CasingTier.TITANIUM.gaugeRange, CasingTier.TITANIUM.gaugeRequestInterval, CasingTier.TITANIUM.gaugeMaxCrafts, CasingTier.TITANIUM.gaugeRestockStacks);

        info(registration, CasingExpansion.STEEL_TUBE_LAUNCHER.get(), "createevenmorerecipes.jei.casing_expansion.tube_launcher",
            SteelTubeLauncherBlock.BE.MAX_RANGE);
        info(registration, CasingExpansion.TITANIUM_CRYO_VAULT.get(), "createevenmorerecipes.jei.casing_expansion.cryo_vault",
            TitaniumCryoVaultBlock.BE.MAX_ITEMS);
    }

    private static void info(IRecipeRegistration registration, ItemLike item, String key, Object... args) {
        registration.addItemStackInfo(List.of(new ItemStack(item)), Component.translatable(key, args));
    }

    private CasingExpansionJEI() {}
}
