package com.more_recipes.even_more_recipes.fluids3.ponder;

import com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder;

import net.createmod.ponder.api.registration.PonderTagRegistrationHelper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

/**
 * The "Fluid Expansion III" Ponder tag (its title and description are read by {@code tools/gen_ponder_lang.py}, so keep them
 * as plain string literals). Called from {@code KineticPonderTags.register}: the mod has one Ponder plugin.
 * <p>
 * The tag screen only shows items that have a scene, so listing an id before its scene is written is harmless.
 */
public final class Fluids3PonderTags {

    public static final ResourceLocation FLUIDS3 = KineticPonder.id("fluids3");

    private Fluids3PonderTags() {}

    /** Every item with a Fluid Expansion III scene: add new ones here as well as in a scene group. */
    public static final String[] ITEMS = {
        // Earth: wells, water collectors, Spa Bath
        "aquifer_well", "geothermal_well", "compressed_aquifer_well", "compressed_geothermal_well", "rain_catcher", "rain_barrel",
        "atmospheric_water_generator", "compressed_atmospheric_water_generator", "spa_bath",

        // Power and Thermal
        "hydro_turbine", "binary_cycle_turbine", "compressed_hydro_turbine", "compressed_binary_cycle_turbine", "redox_charger",
        "redox_discharger", "compressed_redox_charger", "compressed_redox_discharger", "heat_pump", "compressed_heat_pump",

        // Exotic Chemistry
        "titanium_chemical_reactor", "compressed_titanium_chemical_reactor", "ozone_generator", "compressed_ozone_generator",
        "ptfe_fluid_pipe", "ptfe_fluid_tank", "compressed_ptfe_fluid_pipe", "compressed_ptfe_fluid_tank", "ptfe_tape",
    };

    public static void register(PonderTagRegistrationHelper<ResourceLocation> helper) {
        helper.registerTag(FLUIDS3)
            .addToIndex()
            .item(BuiltInRegistries.ITEM.get(KineticPonder.id("hydro_turbine")), true, false)
            .title("Fluid Expansion III")
            .description("Aquifers and geothermal fields, rain and air water, turbines, flow batteries, heat pumps and superacid chemistry")
            .register();

        var tag = helper.addToTag(FLUIDS3);
        for (String item : ITEMS)
            tag.add(KineticPonder.id(item));
    }
}
