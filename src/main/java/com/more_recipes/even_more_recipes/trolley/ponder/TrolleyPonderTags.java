package com.more_recipes.even_more_recipes.trolley.ponder;

import com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder;

import net.createmod.ponder.api.registration.PonderTagRegistrationHelper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

/**
 * The "Overhead Trolleys" Ponder tag (title and description are read by {@code tools/gen_ponder_lang.py}, so keep them as
 * plain string literals). Called from {@code KineticPonderTags.register}: the mod has one Ponder plugin.
 */
public final class TrolleyPonderTags {

    public static final ResourceLocation TROLLEYS = KineticPonder.id("trolleys");

    private TrolleyPonderTags() {}

    /** Every item with a trolley scene: add new ones here as well as in the scene class. */
    public static final String[] ITEMS = {
        "overhead_rail", "bronze_overhead_rail", "steel_overhead_rail", "titanium_overhead_rail", "blazesteel_overhead_rail", "cryosteel_overhead_rail",
        "trolley", "express_trolley", "cargo_crate_trolley", "compressed_trolley", "trolley_depot", "drive_wheel",
        "loading_station", "addressed_station", "package_stop", "trolley_buffer",
        "rail_switch", "signal_block", "rail_booster", "rail_brake", "trolley_detector", "sorting_yard",
        "trolley_bearing", "trolley_rack", "trolley_lock", "trolley_painter", "trolley_display_stand", "colour_sorter", "cryosteel_trolley", "hyper_trolley",
        "route_card", "timetable_depot", "waypoint_post", "route_copier", "station_bell", "rail_call_button",
        "overflow_switch", "ratio_switch", "merge_gate", "fill_detector", "cargo_detector", "line_monitor",
        "tanker_trolley", "compressed_tanker_trolley", "insulated_tanker_trolley", "fluid_station", "addressed_fluid_station", "fluid_detector",
        "trolley_bearing_ii", "trolley_rack_ii", "trolley_address_plate", "trolley_cargo_filter", "self_drive_motor", "upgrade_bench", "upgrade_template", "trolley_service_bay", "lubricator_arm", "wear_detector", "trolley_maintenance_kit", "sealed_bearing", "trolley_inserter", "trolley_assembler", "auto_painter", "route_programmer", "cargo_dumper", "bulk_loader", "trolley_ejector", "dispatch_controller", "demand_station", "parking_yard", "dispatch_monitor", "priority_tag", "order_ticket", "freight_requester", "stock_loading_station", "restock_station", "freight_board", "shortage_alarm", "gauge_station", "batch_station", "cross_dock", "overflow_warehouse", "address_switch", "return_stamp", "vault_dock", "compressed_vault_dock", "fluid_dock", "floor_grabber", "freight_trolley", "hopper_trolley", "tractor_trolley", "trolley_coupler", "decoupling_yard", "train_station", "train_signal", "train_board",
    };

    public static void register(PonderTagRegistrationHelper<ResourceLocation> helper) {
        helper.registerTag(TROLLEYS)
            .addToIndex()
            .item(BuiltInRegistries.ITEM.get(KineticPonder.id("trolley")), true, false)
            .title("Overhead Trolleys")
            .description("Ceiling rails, trolleys, stations, switches, signals, routes and tankers for moving items, packages and fluids")
            .register();

        var tag = helper.addToTag(TROLLEYS);
        for (String item : ITEMS)
            tag.add(KineticPonder.id(item));
    }
}
