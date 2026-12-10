package com.more_recipes.even_more_recipes.compat.jei;

import java.util.List;

import com.more_recipes.even_more_recipes.canister.Canisters;
import com.more_recipes.even_more_recipes.fluids.ExpansionFluids;
import com.more_recipes.even_more_recipes.hardware.upgrade.MachineUpgrades;
import com.more_recipes.even_more_recipes.titanium.Titanium;
import com.more_recipes.even_more_recipes.titanium.decor.TitaniumDecor;

import mezz.jei.api.neoforge.NeoForgeTypes;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * JEI "info" pages for Titanium ({@code createevenmorerecipes.info.titanium.*}).
 */
final class TitaniumInfo {

    private static final String KEY = "createevenmorerecipes.info.titanium.";

    static void register(IRecipeRegistration registration) {
        registration.addItemStackInfo(
            List.of(Titanium.SPONGE.toStack(), Titanium.INGOT.toStack(), Titanium.NUGGET.toStack(), Titanium.SHEET.toStack()),
            Component.translatable(KEY + "titanium"));
        registration.addItemStackInfo(
            List.of(Titanium.ROD.toStack(), Titanium.GEAR.toStack(), Titanium.BOLTS.toStack(), Titanium.SPRING.toStack(),
                Titanium.OFFCUTS.toStack()),
            Component.translatable(KEY + "parts"));
        registration.addItemStackInfo(Canisters.TITANIUM.toStack(), Component.translatable(KEY + "canister"));
        registration.addItemStackInfo(
            List.of(MachineUpgrades.TITANIUM_BEARING_KIT.toStack(), MachineUpgrades.TITANIUM_GEARSET.toStack()),
            Component.translatable(KEY + "upgrades"));
        registration.addItemStackInfo(TitaniumDecor.TITANIUM_CASING.toStack(), Component.translatable(KEY + "casing"));

        registration.addIngredientInfo(
            new FluidStack(ExpansionFluids.TITANIUM_TETRACHLORIDE.source().get(), 1000),
            NeoForgeTypes.FLUID_STACK,
            Component.translatable(KEY + "titanium_tetrachloride"));
        registration.addIngredientInfo(
            new FluidStack(Titanium.MOLTEN_TITANIUM.source().get(), 1000),
            NeoForgeTypes.FLUID_STACK,
            Component.translatable(KEY + "molten_titanium"));
    }

    private TitaniumInfo() {}
}
