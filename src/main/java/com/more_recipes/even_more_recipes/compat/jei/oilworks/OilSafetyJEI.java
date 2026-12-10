package com.more_recipes.even_more_recipes.compat.jei.oilworks;

import com.more_recipes.even_more_recipes.oilworks.decor.OilMaterials;
import com.more_recipes.even_more_recipes.oilworks.pig.PipelinePigs;
import com.more_recipes.even_more_recipes.oilworks.safety.OilSafety;

import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

/** JEI info pages of Oil Works O1 and the materials: Gas Detector (with Flash Fire), Pipeline Pig and Launcher, materials. */
public final class OilSafetyJEI {
    private static final String KEY = "createevenmorerecipes.info.oilworks.";

    private OilSafetyJEI() {}

    public static void register(IRecipeRegistration registration) {
        info(registration, OilSafety.GAS_DETECTOR_ITEM.get(), "gas_detector");
        info(registration, OilSafety.GAS_DETECTOR_ITEM.get(), "flash_fire");
        info(registration, PipelinePigs.PIG.get(), "pipeline_pig");
        info(registration, PipelinePigs.LAUNCHER_ITEM.get(), "pig_launcher");
        info(registration, OilMaterials.PETROLEUM_COKE.get(), "petroleum_coke");
        info(registration, OilMaterials.CARBON_BLACK.get(), "carbon_black");
        info(registration, OilMaterials.GRAPHITE_ELECTRODE.get(), "graphite_electrode");
        info(registration, OilMaterials.SYNTHETIC_FIBRE.get(), "synthetic_fibre");
        info(registration, OilMaterials.PARACHUTE.get(), "parachute");
        info(registration, OilMaterials.TAR_PAPER.get(), "tar_paper");
        info(registration, OilMaterials.ASPHALT_SHINGLES.get(), "asphalt_shingles");
        info(registration, OilMaterials.ROAD_MARKING_WHITE.get(), "road_marking");
        info(registration, OilMaterials.ROAD_MARKING_YELLOW.get(), "road_marking");
        info(registration, OilMaterials.TYRE_STACK.get(), "tyre_stack");
        info(registration, OilMaterials.PARAFFIN_CANDLE.get(), "paraffin_candle");
    }

    private static void info(IRecipeRegistration registration, ItemLike item, String id) {
        registration.addItemStackInfo(new ItemStack(item), Component.translatable(KEY + id));
    }
}
