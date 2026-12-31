package com.more_recipes.even_more_recipes.compat.jei;

import java.util.List;

import com.more_recipes.even_more_recipes.industry.Industry;
import com.more_recipes.even_more_recipes.industry.IndustryFluids;
import com.more_recipes.even_more_recipes.industry.asphalt.Asphalts;
import com.more_recipes.even_more_recipes.industry.chiller.Chillers;
import com.more_recipes.even_more_recipes.industry.crucible.Crucibles;
import com.more_recipes.even_more_recipes.industry.distillation.Distillation;
import com.more_recipes.even_more_recipes.industry.distillation.compressed.CompressedDistillation;
import com.more_recipes.even_more_recipes.industry.distillation.condenser.Condensers;
import com.more_recipes.even_more_recipes.industry.distillation.valve.DrawOffValves;
import com.more_recipes.even_more_recipes.industry.exchanger.HeatExchangers;
import com.more_recipes.even_more_recipes.industry.extractor.Extractors;
import com.more_recipes.even_more_recipes.industry.fabricator.Fabricators;
import com.more_recipes.even_more_recipes.industry.flare.FlareStacks;
import com.more_recipes.even_more_recipes.industry.decor.SteelDecor;
import com.more_recipes.even_more_recipes.industry.forge.PressureForges;
import com.more_recipes.even_more_recipes.industry.paraffin.Paraffin;
import com.more_recipes.even_more_recipes.industry.salvager.Salvagers;
import com.more_recipes.even_more_recipes.ore_processing.OreProcessing;

import mezz.jei.api.neoforge.NeoForgeTypes;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * JEI "info" pages of the Industry update ({@code createevenmorerecipes.info.industry.*}): one per machine, one each for
 * Hardened Steel and the Blazesteel Rod, and one per fluid naming its sources and uses. The numbers in that text
 * (tank sizes, burn rates, yields, stress) are copied by hand from the code: update both together.
 */
final class IndustryInfo {

    private static final String KEY = "createevenmorerecipes.info.industry.";

    static void register(IRecipeRegistration registration) {
        registration.addItemStackInfo(List.of(Crucibles.CRUCIBLE_ITEM.toStack(), Crucibles.COMPRESSED_CRUCIBLE_ITEM.toStack()),
            Component.translatable(KEY + "steel_crucible"));
        registration.addItemStackInfo(HeatExchangers.HEAT_EXCHANGER_ITEM.toStack(), Component.translatable(KEY + "heat_exchanger"));
        registration.addItemStackInfo(FlareStacks.FLARE_STACK_ITEM.toStack(), Component.translatable(KEY + "flare_stack"));
        registration.addItemStackInfo(Distillation.COLUMN_ITEM.toStack(), Component.translatable(KEY + "distillation_column"));
        registration.addItemStackInfo(Distillation.SEGMENT_ITEM.toStack(), Component.translatable(KEY + "distillation_segment"));
        registration.addItemStackInfo(Condensers.CONDENSER_ITEM.toStack(), Component.translatable(KEY + "distillation_condenser"));
        registration.addItemStackInfo(DrawOffValves.VALVE_ITEM.toStack(), Component.translatable(KEY + "distillation_valve"));
        registration.addItemStackInfo(List.of(CompressedDistillation.COLUMN_ITEM.toStack(), CompressedDistillation.SEGMENT_ITEM.toStack()),
            Component.translatable(KEY + "compressed_distillation"));
        registration.addItemStackInfo(Chillers.CHILLER.stack(), Component.translatable(KEY + "cryo_chiller"));
        registration.addItemStackInfo(com.more_recipes.even_more_recipes.quartz.frost.FrostMachines.COMPRESSED_CHILLER.stack(), Component.translatable(KEY + "compressed_cryo_chiller"));
        registration.addItemStackInfo(Salvagers.SALVAGER.stack(), Component.translatable(KEY + "salvager"));
        registration.addItemStackInfo(Salvagers.COMPRESSED_SALVAGER.stack(), Component.translatable(KEY + "compressed_salvager"));
        registration.addItemStackInfo(Extractors.EXTRACTOR.stack(), Component.translatable(KEY + "enchantment_extractor"));
        registration.addItemStackInfo(PressureForges.PRESSURE_FORGE.stack(), Component.translatable(KEY + "pressure_forge"));
        registration.addItemStackInfo(Fabricators.FABRICATOR.stack(), Component.translatable(KEY + "mechanism_fabricator"));
        registration.addItemStackInfo(List.of(Chillers.RED_HOT_STEEL_SHEET.toStack(), Industry.HARDENED_STEEL_SHEET.toStack(),
            Industry.HARDENED_STEEL_GEAR.toStack()), Component.translatable(KEY + "hardened_steel"));
        registration.addItemStackInfo(Industry.BLAZESTEEL_ROD.toStack(), Component.translatable(KEY + "blazesteel_rod"));
        registration.addItemStackInfo(Asphalts.ASPHALT_ITEM.toStack(), Component.translatable(KEY + "asphalt"));

        fluid(registration, IndustryFluids.COOLANT, "coolant");
        fluid(registration, IndustryFluids.DISTILLED_WATER, "distilled_water");
        fluid(registration, IndustryFluids.TAR, "tar");
        fluid(registration, IndustryFluids.NAPHTHA, "naphtha");
        fluid(registration, IndustryFluids.ETHANOL, "ethanol");
        fluid(registration, IndustryFluids.FUEL_OIL, "fuel_oil");
        fluid(registration, IndustryFluids.KEROSENE, "kerosene");
        fluid(registration, IndustryFluids.FUEL_GAS, "fuel_gas");
        fluid(registration, IndustryFluids.GLYCERIN, "glycerin");
        fluid(registration, IndustryFluids.BLACK_LIQUOR, "black_liquor");

        registration.addItemStackInfo(List.of(Paraffin.PARAFFIN_WAX.toStack(), Paraffin.PARAFFIN_BLOCK_ITEM.toStack()),
            Component.translatable(KEY + "paraffin_wax"));
        registration.addItemStackInfo(SteelDecor.tabItems(), Component.translatable(KEY + "steel_decor"));
    }

    private static void fluid(IRecipeRegistration registration, OreProcessing.Slurry fluid, String id) {
        registration.addIngredientInfo(new FluidStack(fluid.source().get(), 1000), NeoForgeTypes.FLUID_STACK,
            Component.translatable(KEY + id));
    }

    private IndustryInfo() {}
}
