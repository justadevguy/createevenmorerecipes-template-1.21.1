package com.more_recipes.even_more_recipes.ironworks.hammer;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * I6: Cast Iron Trip Hammer — kinetic forging machine that runs {@code hammering} recipes.
 */
public final class CastIronTripHammers {

    public static final int STRESS_PER_RPM = 8;

    public static final Machine<CastIronTripHammerBlock, CastIronTripHammerBlockEntity> CAST_IRON_TRIP_HAMMER =
        WorkshopMachines.register(
            "cast_iron_trip_hammer",
            props -> new CastIronTripHammerBlock(props, false),
            (type, pos, state) -> new CastIronTripHammerBlockEntity(type, pos, state, false),
            WorkshopMachines.properties(MapColor.COLOR_GRAY));

    static {
        WorkshopMachines.armPoint("cast_iron_trip_hammer", CAST_IRON_TRIP_HAMMER.block());
    }

    private CastIronTripHammers() {}

    public static void init() {}

    public static void commonSetup() {
        WorkshopMachines.stress(CAST_IRON_TRIP_HAMMER.block(), STRESS_PER_RPM, false);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        CastIronTripHammerBlockEntity.registerCapabilities(event, CAST_IRON_TRIP_HAMMER.type().get());
    }

    public static ItemStack tabItem() {
        return CAST_IRON_TRIP_HAMMER.stack();
    }
}
