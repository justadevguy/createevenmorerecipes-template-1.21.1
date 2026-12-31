package com.more_recipes.even_more_recipes.compat.jei;

import java.util.List;

import com.more_recipes.even_more_recipes.fortified.decor.FortifiedDecor;
import com.more_recipes.even_more_recipes.hardware.upgrade.MachineUpgrades;
import com.more_recipes.even_more_recipes.utility_alloys.materials.UtilityMetal;
import com.more_recipes.even_more_recipes.utility_alloys.materials.UtilityMetals;

import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;

/** JEI info pages of Fortified Steel (text from {@code tools/fortified/gen_fortified*.py}, numbers copied from their recipes and {@code MachineUpgrades}). */
final class FortifiedJEI {

    static void registerRecipes(IRecipeRegistration registration) {
        UtilityMetals.MetalSet set = UtilityMetals.get(UtilityMetal.FORTIFIED_STEEL);
        registration.addItemStackInfo(List.of(set.ingot().toStack(), set.sheetBlockItem().toStack()), Component.translatable("createevenmorerecipes.info.fortified.fortified_steel"));
        registration.addItemStackInfo(List.of(MachineUpgrades.FORTIFIED_BEARING_KIT.toStack(), MachineUpgrades.FORTIFIED_GEARSET.toStack()),
            Component.translatable("createevenmorerecipes.info.fortified.upgrades"));
        registration.addItemStackInfo(FortifiedDecor.FORTIFIED_CASING.toStack(), Component.translatable("createevenmorerecipes.info.fortified.casing"));
        registration.addItemStackInfo(List.of(FortifiedDecor.FORTIFIED_PLATING.toStack(), FortifiedDecor.FORTIFIED_GRATING.toStack(),
                FortifiedDecor.FORTIFIED_CATWALK.toStack(), FortifiedDecor.FORTIFIED_BARS.toStack(), FortifiedDecor.FORTIFIED_DOOR_ITEM.toStack(),
                FortifiedDecor.FORTIFIED_LAMP.toStack()),
            Component.translatable("createevenmorerecipes.info.fortified.decor"));
    }

    private FortifiedJEI() {}
}
