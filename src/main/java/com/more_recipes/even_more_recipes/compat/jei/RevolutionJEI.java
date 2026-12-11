package com.more_recipes.even_more_recipes.compat.jei;

import java.util.List;

import com.more_recipes.even_more_recipes.revolution.RevolutionFluids;
import com.more_recipes.even_more_recipes.revolution.RevolutionItems;
import com.more_recipes.even_more_recipes.revolution.bronze.BronzeMachines;
import com.more_recipes.even_more_recipes.revolution.cast_iron.CastIronMachines;
import com.more_recipes.even_more_recipes.revolution.drafting.DraftingTables;
import com.more_recipes.even_more_recipes.revolution.power.SteelPower;
import com.more_recipes.even_more_recipes.revolution.steel.SteelManufacturing;
import com.more_recipes.even_more_recipes.revolution.tiers.RevolutionTiers;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;

import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.neoforge.NeoForgeTypes;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * JEI integration for the Industrial Revolution update.
 */
public final class RevolutionJEI {

    private RevolutionJEI() {}

    public static void addCategories(List<CreateRecipeCategory<?>> categories) {
    }

    public static void registerRecipes(IRecipeRegistration registration) {
        registration.addIngredientInfo(new ItemStack(RevolutionItems.CASTING_MECHANISM.get()), VanillaTypes.ITEM_STACK,
            Component.translatable("createevenmorerecipes.info.revolution.casting_mechanism"));
        registration.addIngredientInfo(new ItemStack(RevolutionItems.INDUSTRIAL_MECHANISM.get()), VanillaTypes.ITEM_STACK,
            Component.translatable("createevenmorerecipes.info.revolution.industrial_mechanism"));
        registration.addIngredientInfo(new ItemStack(RevolutionItems.MACHINING_BLUEPRINT.get()), VanillaTypes.ITEM_STACK,
            Component.translatable("createevenmorerecipes.info.revolution.machining_blueprint"));
        registration.addIngredientInfo(new ItemStack(DraftingTables.DRAFTING_TABLE_ITEM.get()), VanillaTypes.ITEM_STACK,
            Component.translatable("createevenmorerecipes.info.revolution.drafting_table"));
        registration.addIngredientInfo(new FluidStack(RevolutionFluids.PRODUCER_GAS.source().get(), 1000), NeoForgeTypes.FLUID_STACK,
            Component.translatable("createevenmorerecipes.info.revolution.producer_gas"));
        info(registration, BronzeMachines.CONE_CRUSHER.item(), "cone_crusher");
        info(registration, BronzeMachines.VIBRATORY_CLASSIFIER.item(), "vibratory_classifier");
        info(registration, BronzeMachines.INDEXING_TABLE.item(), "indexing_table");
        info(registration, BronzeMachines.ROLLING_MILL.item(), "rolling_mill");
        info(registration, BronzeMachines.ECONOMIZER.item(), "economizer");
        info(registration, BronzeMachines.STEAM_CONDENSER.item(), "steam_condenser");
        info(registration, BronzeMachines.BATCH_COUNTER.item(), "batch_counter");
        info(registration, CastIronMachines.ROTARY_KILN.item(), "rotary_kiln");
        info(registration, CastIronMachines.ROTARY_KILN_DRUM_ITEM, "rotary_kiln_drum");
        info(registration, CastIronMachines.BALL_MILL.item(), "ball_mill");
        info(registration, CastIronMachines.FILTER_PRESS.item(), "filter_press");
        info(registration, CastIronMachines.HYDRAULIC_HAMMER.item(), "hydraulic_hammer");
        info(registration, CastIronMachines.PARTS_TUMBLER.item(), "parts_tumbler");
        info(registration, CastIronMachines.PRODUCER_GASIFIER.item(), "producer_gasifier");
        info(registration, CastIronMachines.CAM_SEQUENCER.item(), "cam_sequencer");
        info(registration, SteelManufacturing.CONTINUOUS_CASTER.item(), "continuous_caster");
        info(registration, SteelManufacturing.CNC_MILL.item(), "cnc_mill");
        info(registration, SteelManufacturing.PLASMA_CUTTER.item(), "plasma_cutter");
        info(registration, SteelManufacturing.WELDING_STATION.item(), "welding_station");
        info(registration, SteelPower.COMPOUND_TURBINE.item(), "compound_turbine");
        info(registration, SteelPower.TURBINE_STAGE_ITEM, "turbine_stage");
        info(registration, SteelPower.HRSG_BOILER.item(), "hrsg_boiler");
        info(registration, SteelPower.INDUCTION_FURNACE.item(), "induction_furnace");
        info(registration, SteelPower.BAGHOUSE.item(), "baghouse");
        info(registration, SteelPower.INDUSTRIAL_PLC.item(), "industrial_plc");
        info(registration, SteelPower.OPTICAL_SCANNER.item(), "optical_scanner");
        info(registration, RevolutionTiers.COMPRESSED_CONE_CRUSHER.item(), "compressed_cone_crusher");
        info(registration, RevolutionTiers.COMPRESSED_ROTARY_KILN.item(), "compressed_rotary_kiln");
        info(registration, RevolutionTiers.COMPRESSED_BALL_MILL.item(), "compressed_ball_mill");
        info(registration, RevolutionTiers.COMPRESSED_ROLLING_MILL.item(), "compressed_rolling_mill");
        info(registration, RevolutionTiers.COMPRESSED_CNC_MILL.item(), "compressed_cnc_mill");
        info(registration, RevolutionTiers.PARALLEL_ROLLING_MILL.item(), "parallel_rolling_mill");
        info(registration, RevolutionTiers.PARALLEL_CNC_MILL.item(), "parallel_cnc_mill");
    }

    public static void registerCatalysts(IRecipeCatalystRegistration registration) {
        addCatalyst(registration, "crushing", BronzeMachines.CONE_CRUSHER.block().get());
        addCatalyst(registration, "milling", BronzeMachines.CONE_CRUSHER.block().get());
        addCatalyst(registration, "pressing", BronzeMachines.ROLLING_MILL.block().get());
        addCatalyst(registration, "crushing", CastIronMachines.BALL_MILL.block().get());
        addCatalyst(registration, "milling", CastIronMachines.BALL_MILL.block().get());
        addCatalyst(registration, "pressing", CastIronMachines.FILTER_PRESS.block().get());
        addCatalyst(registration, "pressing", CastIronMachines.HYDRAULIC_HAMMER.block().get());
        addCatalyst(registration, "cutting", SteelManufacturing.PLASMA_CUTTER.block().get());
        addCatalyst(registration, "crushing", RevolutionTiers.COMPRESSED_CONE_CRUSHER.block().get());
        addCatalyst(registration, "crushing", RevolutionTiers.COMPRESSED_BALL_MILL.block().get());
        addCatalyst(registration, "pressing", RevolutionTiers.COMPRESSED_ROLLING_MILL.block().get());
        addCatalyst(registration, "pressing", RevolutionTiers.PARALLEL_ROLLING_MILL.block().get());
    }

    private static void info(IRecipeRegistration registration, java.util.function.Supplier<? extends ItemLike> item, String key) {
        registration.addIngredientInfo(new ItemStack(item.get()), VanillaTypes.ITEM_STACK,
            Component.translatable("createevenmorerecipes.info.revolution." + key));
    }

    private static void addCatalyst(IRecipeCatalystRegistration registration, String createCategory, ItemLike catalyst) {
        registration.getJeiHelpers()
            .getRecipeType(ResourceLocation.fromNamespaceAndPath("create", createCategory))
            .ifPresent(type -> registration.addRecipeCatalysts(type, catalyst));
    }
}
