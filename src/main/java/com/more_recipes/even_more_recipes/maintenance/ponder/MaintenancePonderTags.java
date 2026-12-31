package com.more_recipes.even_more_recipes.maintenance.ponder;

import com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder;
import com.more_recipes.even_more_recipes.maintenance.service.ServiceBays;

import net.createmod.ponder.api.registration.PonderTagRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/**
 * The "Maintenance" Ponder tag (its title and description are read by {@code tools/gen_ponder_lang.py}, so keep them
 * as plain string literals). Called from {@code KineticPonderTags.register}: the mod has one Ponder plugin.
 */
public final class MaintenancePonderTags {

    public static final ResourceLocation MAINTENANCE = KineticPonder.id("maintenance");

    private MaintenancePonderTags() {}

    /** Every item with a Maintenance scene: add new ones here as well as in {@code MaintenanceScenes}. */
    public static final String[] MAINTENANCE_ITEMS = {
        "ice_pack", "packed_ice_pack", "blue_ice_pack", "felt_pad", "cork_mount", "spring_mount", "rubber_isolator",
        "sorting_reagent", "refining_reagent", "zeolite_reagent", "prismatic_reagent", "maintenance_kit", "maintenance_tablet",
        "coolant_jacket", "compressed_coolant_jacket", "cutting_fluid_nozzle", "compressed_cutting_fluid_nozzle",
        "oxygen_lance", "compressed_oxygen_lance",
        "fuel_stabilizer", "combustion_catalyst", "blazing_additive",
        "overdrive_charge", "supercharged_overdrive_charge", "overdrive_coil",
        "bronze_heat_sink", "cast_iron_heat_sink", "steel_heat_sink", "overclock_governor",
        "service_bay", "compressed_service_bay", "service_gauge",
        "booster_injector", "compressed_booster_injector", "booster_cell", "titanium_heat_sink", "cryosteel_heat_sink",
        "cryo_governor", "afterburner", "booster_bay",
    };

    public static void register(PonderTagRegistrationHelper<ResourceLocation> helper) {
        helper.registerTag(MAINTENANCE)
            .addToIndex()
            .item(ServiceBays.SERVICE_BAY_ITEM.get(), true, false)
            .title("Maintenance")
            .description("Stackable machine buffs: Cooling, Damping, Cutting Fluid, Fuel Economy, Overdrive and Byproduct Recovery, the speed cap, and the blocks that keep machines serviced")
            .register();

        var maintenance = helper.addToTag(MAINTENANCE);
        for (String item : MAINTENANCE_ITEMS)
            maintenance.add(KineticPonder.id(item));
    }
}
