package com.more_recipes.even_more_recipes.compat.jei;

import java.util.List;

import com.more_recipes.even_more_recipes.foundry.FoundryFluids;
import com.more_recipes.even_more_recipes.foundry.blast_furnace.BlastFurnaces;
import com.more_recipes.even_more_recipes.foundry.bessemer.BessemerConverters;
import com.more_recipes.even_more_recipes.foundry.decor.FoundryDecor;
import com.more_recipes.even_more_recipes.foundry.firebox.Fireboxes;
import com.more_recipes.even_more_recipes.foundry.materials.FoundryMaterials;
import com.more_recipes.even_more_recipes.foundry.pyrometer.Pyrometers;
import com.more_recipes.even_more_recipes.foundry.stove.HotBlastStoves;
import com.more_recipes.even_more_recipes.ore_processing.OreProcessing;

import mezz.jei.api.neoforge.NeoForgeTypes;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * JEI "info" pages of the Foundry update ({@code createevenmorerecipes.info.foundry.*}): the temperature bands, one per
 * machine and material, Cast Iron and its two fluids. The numbers in that text (temperatures, bonuses, burn times, tank
 * sizes, recipe values) are copied by hand from {@code Temperature}, {@code BlastFurnaceBlockEntity},
 * {@code HotBlastStoveBlockEntity}, {@code CokeFireboxBlockEntity}, {@code BessemerConverterBlockEntity} and the recipe
 * JSON: update both together.
 */
final class FoundryInfo {

    private static final String KEY = "createevenmorerecipes.info.foundry.";

    static void register(IRecipeRegistration registration) {
        registration.addItemStackInfo(List.of(BlastFurnaces.TUYERE.stack(), Pyrometers.PYROMETER_ITEM.toStack()),
            Component.translatable(KEY + "temperature"));
        registration.addItemStackInfo(List.of(BlastFurnaces.CONTROLLER.stack(), BlastFurnaces.COMPRESSED_CONTROLLER.stack(),
            BlastFurnaces.TUYERE.stack(), BlastFurnaces.TAP.stack()), Component.translatable(KEY + "blast_furnace"));
        registration.addItemStackInfo(HotBlastStoves.HOT_BLAST_STOVE_ITEM.toStack(), Component.translatable(KEY + "hot_blast_stove"));
        registration.addItemStackInfo(Fireboxes.COKE_FIREBOX_ITEM.toStack(), Component.translatable(KEY + "coke_firebox"));
        registration.addItemStackInfo(BessemerConverters.CONVERTER.stack(), Component.translatable(KEY + "bessemer_converter"));
        registration.addItemStackInfo(Pyrometers.PYROMETER_ITEM.toStack(), Component.translatable(KEY + "pyrometer"));
        registration.addItemStackInfo(FoundryDecor.SLAG_WOOL_ITEM.toStack(), Component.translatable(KEY + "slag_wool"));
        registration.addItemStackInfo(FoundryMaterials.BASIC_SLAG.toStack(), Component.translatable(KEY + "basic_slag"));
        registration.addItemStackInfo(FoundryMaterials.REFRACTORY_LINING.toStack(), Component.translatable(KEY + "refractory_lining"));
        registration.addItemStackInfo(FoundryMaterials.CASTING_SAND.toStack(), Component.translatable(KEY + "casting_sand"));
        registration.addItemStackInfo(List.of(FoundryMaterials.CAST_IRON_INGOT.toStack(), FoundryMaterials.CAST_IRON_NUGGET.toStack(),
            FoundryMaterials.CAST_IRON_SHEET.toStack(), FoundryMaterials.CAST_IRON_GEAR.toStack(),
            FoundryMaterials.CAST_IRON_FLANGE.toStack(), FoundryMaterials.CAST_IRON_OFFCUTS.toStack()),
            Component.translatable(KEY + "cast_iron"));

        fluid(registration, FoundryFluids.MOLTEN_CAST_IRON, "molten_cast_iron");
        fluid(registration, FoundryFluids.COKE_OVEN_GAS, "coke_oven_gas");
    }

    private static void fluid(IRecipeRegistration registration, OreProcessing.Slurry fluid, String id) {
        registration.addIngredientInfo(new FluidStack(fluid.source().get(), 1000), NeoForgeTypes.FLUID_STACK,
            Component.translatable(KEY + id));
    }

    private FoundryInfo() {}
}
