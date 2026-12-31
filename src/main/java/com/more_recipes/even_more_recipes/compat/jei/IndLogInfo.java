package com.more_recipes.even_more_recipes.compat.jei;

import com.more_recipes.even_more_recipes.indlog.IndLog;
import com.more_recipes.even_more_recipes.indlog.twins.IndTwins;
import com.more_recipes.even_more_recipes.indlog.bulk.IndBulk;
import com.more_recipes.even_more_recipes.indlog.floor.IndFloor;

import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

/**
 * JEI info pages for Industrial Logistics. Numbers copied from LineFeederBlockEntity (Batches to 64),
 * FluidProductionPortBlockEntity (18 empties), ProductionPlannerBlockEntity (4 levels, 60 ticks), ProductionPortBlockEntity
 * (BLOCKED_AFTER 200 ticks, WINDOW 24000 ticks), AndonTowerBlockEntity and ShiftTimerBlockEntity (1 to 24 hours, 1 to 7 days), FreightContainerItem (81 slots), PalletItem (108 slots),
 * FreightFrogportBlock (reach 32, 3x throw, 27 slots), IndBulk (512 buckets), RackBlockEntity.Kind (6 and 8 slots),
 * PumpingStationBlockEntity (4 mB per tick per RPM, 8 SU), IndFloor (Gravity Roller speeds), FreightLiftBlockEntity (range 64, 1 block per
 * second per 8 RPM, 4 SU), RackingBayBlockEntity.Tier (6 x 8, 9 x 16, 12 x 32 stacks), PickingDisplayBlockEntity (5 lines, once a second).
 */
public final class IndLogInfo {

    private IndLogInfo() {}

    public static void register(IRecipeRegistration reg) {
        addInfo(reg, IndLog.LINE_FEEDER_ITEM.get(), "line_feeder");
        addInfo(reg, IndLog.FLUID_PRODUCTION_PORT_ITEM.get(), "fluid_production_port");
        addInfo(reg, IndLog.PRODUCTION_PLANNER_ITEM.get(), "production_planner");
        addInfo(reg, IndLog.LINE_METER_ITEM.get(), "line_efficiency_meter");
        addInfo(reg, IndLog.ANDON_TOWER_ITEM.get(), "andon_tower");
        addInfo(reg, IndLog.SHIFT_TIMER_ITEM.get(), "shift_timer");
        addInfo(reg, IndLog.CONTAINER_PACKAGER_ITEM.get(), "container_packager");
        addInfo(reg, IndLog.PALLET_WRAPPER_ITEM.get(), "pallet_wrapper");
        addInfo(reg, IndLog.FREIGHT_FROGPORT_ITEM.get(), "freight_frogport");
        addInfo(reg, IndLog.FREIGHT_POSTBOX_ITEM.get(), "freight_postbox");
        addInfo(reg, IndLog.FREIGHT_CONTAINER.get(), "freight_container");
        addInfo(reg, IndLog.PALLET.get(), "pallet");
        addInfo(reg, IndBulk.TANK_CONTAINER.get(), "tank_container");
        addInfo(reg, IndBulk.CANISTER_RACK.item().get(), "canister_rack");
        addInfo(reg, IndBulk.CYLINDER_RACK.item().get(), "cylinder_rack");
        addInfo(reg, IndBulk.FLUID_ROUTER.item().get(), "fluid_router");
        addInfo(reg, IndBulk.PUMPING_STATION.item().get(), "pumping_station");
        addInfo(reg, IndFloor.GRAVITY_ROLLER_ITEM.get(), "gravity_roller");
        addInfo(reg, IndFloor.STEEL_GRAVITY_ROLLER_ITEM.get(), "steel_gravity_roller");
        addInfo(reg, IndFloor.BLAZESTEEL_GRAVITY_ROLLER_ITEM.get(), "blazesteel_gravity_roller");
        addInfo(reg, IndFloor.FREIGHT_LIFT.item().get(), "freight_lift");
        addInfo(reg, IndFloor.RACKING_BAY.item().get(), "racking_bay");
        addInfo(reg, IndFloor.HEAVY_RACKING_BAY.item().get(), "heavy_racking_bay");
        addInfo(reg, IndFloor.COMPRESSED_RACKING_BAY.item().get(), "compressed_racking_bay");
        addInfo(reg, IndFloor.PICKING_DISPLAY.item().get(), "picking_display");
        addInfo(reg, IndFloor.CROSS_DOCK_GATE.item().get(), "cross_dock_gate");
        addInfo(reg, IndTwins.COMPRESSED_LINE_FEEDER_ITEM.get(), "compressed_line_feeder");
        addInfo(reg, IndTwins.SUPERCOMPRESSED_LINE_FEEDER_ITEM.get(), "supercompressed_line_feeder");
        addInfo(reg, IndTwins.COMPRESSED_CONTAINER_PACKAGER_ITEM.get(), "compressed_container_packager");
        addInfo(reg, IndTwins.SUPERCOMPRESSED_CONTAINER_PACKAGER_ITEM.get(), "supercompressed_container_packager");
        addInfo(reg, IndTwins.COMPRESSED_PUMPING_STATION.item().get(), "compressed_pumping_station");
        addInfo(reg, IndTwins.SUPERCOMPRESSED_PUMPING_STATION.item().get(), "supercompressed_pumping_station");
    }

    private static void addInfo(IRecipeRegistration reg, ItemLike item, String id) {
        reg.addIngredientInfo(new ItemStack(item), VanillaTypes.ITEM_STACK,
            Component.translatable("createevenmorerecipes.info.indlog." + id));
    }
}
