package com.more_recipes.even_more_recipes.hardware.storage;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/** Part storage blocks: kegs, spools, bundles, crates and springs crates. */
public final class HardwareStorage {

    private HardwareStorage() {}

    public static void init() {}

    public static void register(IEventBus modEventBus) {}

    public static void commonSetup() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {}

    public static List<ItemStack> tabItems() {
        return new ArrayList<>();
    }
}
