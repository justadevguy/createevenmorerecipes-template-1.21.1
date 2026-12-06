package com.more_recipes.even_more_recipes.hardware.upgrade;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/** Machine Upgrade items (bearing kits, gearsets and spring loaders) fitted to Workshop machines. */
public final class MachineUpgrades {

    private MachineUpgrades() {}

    public static void init() {}

    public static void register(IEventBus modEventBus) {}

    public static void commonSetup() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {}

    public static List<ItemStack> tabItems() {
        return new ArrayList<>();
    }
}
