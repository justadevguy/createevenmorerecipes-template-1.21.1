package com.more_recipes.even_more_recipes.compat.jei;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.canister.Canisters;
import com.more_recipes.even_more_recipes.hardware.upgrade.MachineUpgrades;
import com.more_recipes.even_more_recipes.industry4.Industry4;
import com.more_recipes.even_more_recipes.industry4.decor.CarbonSteelDecor;
import com.more_recipes.even_more_recipes.industry4.Industry4Kind;
import com.more_recipes.even_more_recipes.utility_alloys.materials.UtilityMetal;
import com.more_recipes.even_more_recipes.utility_alloys.materials.UtilityMetals;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;

import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/**
 * JEI of Industry IV: a page per machine ({@link Industry4Category}) and an info page per machine plus one on the Carbon
 * Steel chain. Numbers in the lang text ({@code createevenmorerecipes.info.industry4.*}) are copied from the code and the
 * recipes ({@code tools/industry4/gen_industry4.py} writes both).
 */
final class Industry4JEI {

    private static final String KEY = "createevenmorerecipes.info.industry4.";

    static void addCategories(List<CreateRecipeCategory<?>> categories) {
        for (Industry4Kind kind : Industry4Kind.values())
            categories.add(Industry4Category.create(kind));
    }

    static void registerRecipes(IRecipeRegistration registration) {
        for (Industry4Kind kind : Industry4Kind.values())
            registration.addItemStackInfo(List.of(Industry4.machine(kind).stack(), Industry4.compressedMachine(kind).stack()),
                Component.translatable(KEY + kind.id));
        registration.addItemStackInfo(List.of(Industry4.DEGASSED_STEEL_BILLET.toStack(), Industry4.BLISTER_STEEL_BAR.toStack()),
            Component.translatable(KEY + "carbon_steel_chain"));
        registration.addItemStackInfo(List.of(UtilityMetals.get(UtilityMetal.CARBON_STEEL).sheetBlockItem().toStack()),
            Component.translatable(KEY + "carbon_steel_chain"));
        registration.addItemStackInfo(Industry4.parts().stream().map(part -> part.toStack()).toList(),
            Component.translatable(KEY + "carbon_steel_parts"));
        registration.addItemStackInfo(Industry4.castIronParts().stream().map(part -> part.toStack()).toList(),
            Component.translatable(KEY + "cast_iron_parts"));
        registration.addItemStackInfo(Industry4.steelLineParts().stream().map(part -> part.toStack()).toList(),
            Component.translatable(KEY + "steel_line_parts"));
        registration.addItemStackInfo(Industry4.heavyParts().stream().map(part -> part.toStack()).toList(),
            Component.translatable(KEY + "heavy_parts"));
        registration.addItemStackInfo(Industry4.forgeParts().stream().map(part -> part.toStack()).toList(),
            Component.translatable(KEY + "forge_parts"));
        registration.addItemStackInfo(Industry4.cryoParts().stream().map(part -> part.toStack()).toList(),
            Component.translatable(KEY + "cryo_parts"));
        registration.addItemStackInfo(List.of(MachineUpgrades.CARBON_BEARING_KIT.toStack(), MachineUpgrades.CARBON_GEARSET.toStack()),
            Component.translatable(KEY + "upgrades"));
        registration.addItemStackInfo(List.of(CreateEvenMoreRecipes.CARBON_STEEL_FLUIDS, CreateEvenMoreRecipes.COMPRESSED_CARBON_STEEL_FLUIDS)
                .stream().flatMap(set -> set.items().stream()).map(i -> new ItemStack(i.get())).toList(),
            Component.translatable(KEY + "fluids"));
        registration.addItemStackInfo(Canisters.CARBON_STEEL.toStack(), Component.translatable(KEY + "canister"));
        registration.addItemStackInfo(CarbonSteelDecor.CARBON_STEEL_CASING.toStack(), Component.translatable(KEY + "casing"));
        registration.addItemStackInfo(List.of(CarbonSteelDecor.CARBON_STEEL_PLATING.toStack(), CarbonSteelDecor.CARBON_STEEL_GRATING.toStack(),
                CarbonSteelDecor.CARBON_STEEL_CATWALK.toStack(), CarbonSteelDecor.CARBON_STEEL_BARS.toStack(),
                CarbonSteelDecor.CARBON_STEEL_DOOR_ITEM.toStack(), CarbonSteelDecor.CARBON_STEEL_LAMP.toStack()),
            Component.translatable(KEY + "decor"));
    }

    private Industry4JEI() {}
}
