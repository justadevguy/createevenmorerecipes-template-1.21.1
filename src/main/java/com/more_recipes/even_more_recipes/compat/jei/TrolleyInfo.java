package com.more_recipes.even_more_recipes.compat.jei;

import com.more_recipes.even_more_recipes.trolley.TrolleyDecor;
import com.more_recipes.even_more_recipes.trolley.TrolleyPlatforms;
import com.more_recipes.even_more_recipes.trolley.Trolleys;

import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

/** JEI info pages for the Overhead Trolleys. Numbers copied from Trolleys (8 per line and the rail tiers in RailTier, speeds, headway, boost, brake, pulse), the Depot (16) and the Trolley Buffer (4). */
public final class TrolleyInfo {

    private TrolleyInfo() {}

    public static void register(IRecipeRegistration reg) {
        add(reg, Trolleys.RAIL_ITEM.get(), "overhead_rail");
        add(reg, Trolleys.SWITCH_ITEM.get(), "rail_switch");
        add(reg, Trolleys.DEPOT_ITEM.get(), "trolley_depot");
        add(reg, Trolleys.STATION_ITEM.get(), "loading_station");
        add(reg, Trolleys.WHEEL_ITEM.get(), "drive_wheel");
        add(reg, Trolleys.TROLLEY.get(), "trolley");
        add(reg, Trolleys.ADDRESSED_ITEM.get(), "addressed_station");
        add(reg, Trolleys.PACKAGE_STOP_ITEM.get(), "package_stop");
        add(reg, Trolleys.BUFFER_ITEM.get(), "trolley_buffer");
        add(reg, Trolleys.SIGNAL_ITEM.get(), "signal_block");
        add(reg, Trolleys.BOOSTER_ITEM.get(), "rail_booster");
        add(reg, Trolleys.BRAKE_ITEM.get(), "rail_brake");
        add(reg, Trolleys.DETECTOR_ITEM.get(), "trolley_detector");
        add(reg, Trolleys.BRONZE_RAIL_ITEM.get(), "bronze_overhead_rail");
        add(reg, Trolleys.STEEL_RAIL_ITEM.get(), "steel_overhead_rail");
        add(reg, Trolleys.TITANIUM_RAIL_ITEM.get(), "titanium_overhead_rail");
        add(reg, Trolleys.BLAZESTEEL_RAIL_ITEM.get(), "blazesteel_overhead_rail");
        add(reg, Trolleys.CRYOSTEEL_RAIL_ITEM.get(), "cryosteel_overhead_rail");
        add(reg, Trolleys.YARD_ITEM.get(), "sorting_yard");
        add(reg, Trolleys.EXPRESS_TROLLEY.get(), "express_trolley");
        add(reg, Trolleys.CRATE_TROLLEY.get(), "cargo_crate_trolley");
        add(reg, Trolleys.COMPRESSED_TROLLEY.get(), "compressed_trolley");
        add(reg, Trolleys.CRYOSTEEL_TROLLEY.get(), "cryosteel_trolley");
        add(reg, Trolleys.HYPER_TROLLEY.get(), "hyper_trolley");
        add(reg, Trolleys.BEARING_UPGRADE.get(), "trolley_bearing");
        add(reg, Trolleys.RACK_UPGRADE.get(), "trolley_rack");
        add(reg, Trolleys.LOCK_UPGRADE.get(), "trolley_lock");
        add(reg, Trolleys.BEARING_II_UPGRADE.get(), "trolley_bearing_ii");
        add(reg, Trolleys.BEARING_III_UPGRADE.get(), "trolley_bearing_iii");
        add(reg, Trolleys.RACK_II_UPGRADE.get(), "trolley_rack_ii");
        add(reg, Trolleys.RACK_III_UPGRADE.get(), "trolley_rack_iii");
        add(reg, Trolleys.PLATE_UPGRADE.get(), "trolley_address_plate");
        add(reg, Trolleys.FILTER_UPGRADE.get(), "trolley_cargo_filter");
        add(reg, Trolleys.MOTOR_UPGRADE.get(), "self_drive_motor");
        add(reg, Trolleys.UPGRADE_TEMPLATE.get(), "upgrade_template");
        add(reg, Trolleys.UPGRADE_BENCH_ITEM.get(), "upgrade_bench");
        add(reg, Trolleys.SERVICE_BAY_ITEM.get(), "trolley_service_bay");
        add(reg, Trolleys.LUBRICATOR_ITEM.get(), "lubricator_arm");
        add(reg, Trolleys.MAINTENANCE_KIT.get(), "trolley_maintenance_kit");
        add(reg, Trolleys.WEAR_DETECTOR_ITEM.get(), "wear_detector");
        add(reg, Trolleys.SEALED_BEARING_UPGRADE.get(), "sealed_bearing");
        add(reg, Trolleys.ASSEMBLER_ITEM.get(), "trolley_assembler");
        add(reg, Trolleys.AUTO_PAINTER_ITEM.get(), "auto_painter");
        add(reg, Trolleys.PROGRAMMER_ITEM.get(), "route_programmer");
        add(reg, Trolleys.DUMPER_ITEM.get(), "cargo_dumper");
        add(reg, Trolleys.BULK_LOADER_ITEM.get(), "bulk_loader");
        add(reg, Trolleys.INSERTER_ITEM.get(), "trolley_inserter");
        add(reg, Trolleys.EJECTOR_ITEM.get(), "trolley_ejector");
        add(reg, Trolleys.DISPATCH_ITEM.get(), "dispatch_controller");
        add(reg, Trolleys.DEMAND_ITEM.get(), "demand_station");
        add(reg, Trolleys.PARKING_ITEM.get(), "parking_yard");
        add(reg, Trolleys.DISPATCH_MONITOR_ITEM.get(), "dispatch_monitor");
        add(reg, Trolleys.PRIORITY_TAG.get(), "priority_tag");
        add(reg, Trolleys.ORDER_TICKET.get(), "order_ticket");
        add(reg, Trolleys.REQUESTER_ITEM.get(), "freight_requester");
        add(reg, Trolleys.STOCK_STATION_ITEM.get(), "stock_loading_station");
        add(reg, Trolleys.RESTOCK_STATION_ITEM.get(), "restock_station");
        add(reg, Trolleys.FREIGHT_BOARD_ITEM.get(), "freight_board");
        add(reg, Trolleys.ADDRESS_SWITCH_ITEM.get(), "address_switch");
        add(reg, Trolleys.GAUGE_STATION_ITEM.get(), "gauge_station");
        add(reg, Trolleys.BATCH_STATION_ITEM.get(), "batch_station");
        add(reg, Trolleys.CROSS_DOCK_ITEM.get(), "cross_dock");
        add(reg, Trolleys.WAREHOUSE_ITEM.get(), "overflow_warehouse");
        add(reg, Trolleys.SHORTAGE_ALARM_ITEM.get(), "shortage_alarm");
        add(reg, Trolleys.RETURN_STAMP.get(), "return_stamp");
        add(reg, Trolleys.VAULT_DOCK_ITEM.get(), "vault_dock");
        add(reg, Trolleys.COMPRESSED_VAULT_DOCK_ITEM.get(), "compressed_vault_dock");
        add(reg, Trolleys.FLUID_DOCK_ITEM.get(), "fluid_dock");
        add(reg, Trolleys.FLOOR_GRABBER_ITEM.get(), "floor_grabber");
        add(reg, Trolleys.FREIGHT_TROLLEY.get(), "freight_trolley");
        add(reg, Trolleys.HOPPER_TROLLEY.get(), "hopper_trolley");
        add(reg, Trolleys.TRACTOR_TROLLEY.get(), "tractor_trolley");
        add(reg, Trolleys.COUPLER_ITEM.get(), "trolley_coupler");
        add(reg, Trolleys.DECOUPLING_YARD_ITEM.get(), "decoupling_yard");
        add(reg, Trolleys.TRAIN_STATION_ITEM.get(), "train_station");
        add(reg, Trolleys.TRAIN_SIGNAL_ITEM.get(), "train_signal");
        add(reg, Trolleys.TRAIN_BOARD_ITEM.get(), "train_board");
        add(reg, Trolleys.ROUTE_CARD.get(), "route_card");
        add(reg, Trolleys.WAYPOINT_ITEM.get(), "waypoint_post");
        add(reg, Trolleys.TIMETABLE_ITEM.get(), "timetable_depot");
        add(reg, Trolleys.CALL_BUTTON_ITEM.get(), "rail_call_button");
        add(reg, Trolleys.PAINTER_ITEM.get(), "trolley_painter");
        add(reg, Trolleys.SORTER_ITEM.get(), "colour_sorter");
        add(reg, Trolleys.COPIER_ITEM.get(), "route_copier");
        add(reg, Trolleys.BELL_ITEM.get(), "station_bell");
        add(reg, Trolleys.FILTERED_ITEM.get(), "filtered_station");
        add(reg, Trolleys.TANKER_TROLLEY.get(), "tanker_trolley");
        add(reg, Trolleys.COMPRESSED_TANKER_TROLLEY.get(), "compressed_tanker_trolley");
        add(reg, Trolleys.INSULATED_TANKER_TROLLEY.get(), "insulated_tanker_trolley");
        add(reg, Trolleys.FLUID_STATION_ITEM.get(), "fluid_station");
        add(reg, Trolleys.ADDRESSED_FLUID_STATION_ITEM.get(), "addressed_fluid_station");
        add(reg, Trolleys.DOCK_ITEM.get(), "transshipment_dock");
        add(reg, Trolleys.BRONZE_STATION_ITEM.get(), "bronze_loading_station");
        add(reg, Trolleys.STEEL_STATION_ITEM.get(), "steel_loading_station");
        add(reg, Trolleys.TITANIUM_STATION_ITEM.get(), "titanium_loading_station");
        add(reg, Trolleys.HANGAR_ITEM.get(), "trolley_hangar");
        add(reg, Trolleys.FILL_DETECTOR_ITEM.get(), "fill_detector");
        add(reg, Trolleys.OVERFLOW_SWITCH_ITEM.get(), "overflow_switch");
        add(reg, Trolleys.RATIO_SWITCH_ITEM.get(), "ratio_switch");
        add(reg, Trolleys.MERGE_GATE_ITEM.get(), "merge_gate");
        add(reg, Trolleys.CARGO_DETECTOR_ITEM.get(), "cargo_detector");
        add(reg, Trolleys.LINE_MONITOR_ITEM.get(), "line_monitor");
        add(reg, Trolleys.FLUID_DETECTOR_ITEM.get(), "fluid_detector");
        add(reg, Trolleys.COMPRESSED_RAIL_ITEM.get(), "compressed_overhead_rail");
        add(reg, TrolleyPlatforms.FLOOR_ITEM.get(), "platform_floor");
        add(reg, TrolleyPlatforms.EDGE_ITEM.get(), "platform_edge");
        add(reg, TrolleyPlatforms.RAILING_ITEM.get(), "platform_railing");
        add(reg, Trolleys.RAIL_COVER_ITEM.get(), "rail_cover");
        add(reg, Trolleys.WALL_HATCH_ITEM.get(), "wall_hatch");
        add(reg, Trolleys.DISPLAY_STAND_ITEM.get(), "trolley_display_stand");
        add(reg, TrolleyDecor.GANTRY_SUPPORT_ITEM.get(), "gantry_support");
        add(reg, TrolleyDecor.PLATFORM_CANOPY_ITEM.get(), "platform_canopy");
        add(reg, TrolleyDecor.STATION_SIGN_ITEM.get(), "station_sign");
        add(reg, TrolleyDecor.HANGING_LANTERN_ITEM.get(), "hanging_lantern");
    }

    private static void add(IRecipeRegistration reg, ItemLike item, String id) {
        reg.addIngredientInfo(new ItemStack(item), VanillaTypes.ITEM_STACK, Component.translatable("createevenmorerecipes.info.trolley." + id));
    }
}
