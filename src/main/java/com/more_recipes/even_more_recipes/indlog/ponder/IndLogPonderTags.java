package com.more_recipes.even_more_recipes.indlog.ponder;

import com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder;

import net.createmod.ponder.api.registration.PonderTagRegistrationHelper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

/**
 * The "Industrial Logistics" Ponder tag (title and description are read by {@code tools/gen_ponder_lang.py}, so keep them
 * as plain string literals). Called from {@code KineticPonderTags.register}: the mod has one Ponder plugin.
 */
public final class IndLogPonderTags {

    public static final ResourceLocation INDLOG = KineticPonder.id("industrial_logistics");

    private IndLogPonderTags() {}

    /** Every item with an Industrial Logistics scene: add new ones here as well as in the scene class. */
    public static final String[] ITEMS = {
        "line_feeder", "fluid_production_port", "production_planner", "line_efficiency_meter", "andon_tower", "shift_timer",
        "container_packager", "pallet_wrapper", "freight_frogport", "freight_postbox",
        "canister_rack", "cylinder_rack", "fluid_router", "pumping_station",
        "gravity_roller", "steel_gravity_roller", "blazesteel_gravity_roller", "freight_lift",
        "racking_bay", "heavy_racking_bay", "compressed_racking_bay", "picking_display", "cross_dock_gate",
        "compressed_line_feeder", "supercompressed_line_feeder", "compressed_container_packager",
        "supercompressed_container_packager", "compressed_pumping_station", "supercompressed_pumping_station",
    };

    public static void register(PonderTagRegistrationHelper<ResourceLocation> helper) {
        helper.registerTag(INDLOG)
            .addToIndex()
            .item(BuiltInRegistries.ITEM.get(KineticPonder.id("line_feeder")), true, false)
            .title("Industrial Logistics")
            .description("Demand-driven production lines, freight containers, bulk fluid and gas, and the factory floor")
            .register();

        var tag = helper.addToTag(INDLOG);
        for (String item : ITEMS)
            tag.add(KineticPonder.id(item));
    }
}
