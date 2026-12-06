package com.more_recipes.even_more_recipes.hardware.coil;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/** Coil Winder machines (the Coil Winder tiers: wire and spring coiling). */
public final class CoilWinders {

    private CoilWinders() {}

    public static void init() {}

    public static void register(IEventBus modEventBus) {}

    public static void commonSetup() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {}

    public static List<ItemStack> tabItems() {
        return new ArrayList<>();
    }
}
