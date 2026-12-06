package com.more_recipes.even_more_recipes.hardware.nailgun;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/** Nail Gun, Rivet Gun and Bolt Driver (glue blocks together with fasteners). */
public final class NailGuns {

    private NailGuns() {}

    public static void init() {}

    public static void register(IEventBus modEventBus) {}

    public static void commonSetup() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {}

    public static List<ItemStack> tabItems() {
        return new ArrayList<>();
    }
}
