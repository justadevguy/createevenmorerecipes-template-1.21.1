package com.more_recipes.even_more_recipes.frontier2;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.frontier2.fibre.Fibre;
import com.more_recipes.even_more_recipes.frontier2.gear.Gear;
import com.more_recipes.even_more_recipes.frontier2.textile.Textile;
import com.more_recipes.even_more_recipes.frontier2.mining.Mining;
import com.more_recipes.even_more_recipes.frontier2.tiers.Tiers;
import com.more_recipes.even_more_recipes.frontier2.wood.Woodworks;

import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Hub of the Frontier + Workshop expansion (guide {@code guide/systems/frontier-workshop.md}, plan memory
 * {@code frontier-workshop-plan}). Hooked from {@code Frontier} with one line per method; every chat registers in its own
 * sub-holder (chat 1: {@link Fibre}, package {@code frontier2/fibre/}) and adds ONE line per method here. The fluids are
 * {@link Frontier2Fluids} (generated); their buckets reach the creative tab through {@code FluidExpansion.tabItems}.
 */
public final class Frontier2 {

    private Frontier2() {}

    /** From {@code Frontier.register}, on the mod bus: deferred registers of the chats (chat 2: the armor material). */
    public static void register(IEventBus modEventBus) {
        Textile.register(modEventBus); // chat 2
        Gear.register(modEventBus); // chat 3
        Woodworks.register(modEventBus); // chat 4
        Mining.register(modEventBus); // chat 5
    }

    public static void init() {
        Frontier2Fluids.init();
        Fibre.init(); // chat 1
        Textile.init(); // chat 2
        Gear.init(); // chat 3
        Woodworks.init(); // chat 4
        Mining.init(); // chat 5
        Tiers.init(); // chat 6
        // one line per chat sub-holder: Xxx.init();
    }

    /** In {@code commonSetup}'s {@code enqueueWork}: stress values, fuels, Display Sources. */
    public static void commonSetup() {
        Fibre.commonSetup(); // chat 1
        Textile.commonSetup(); // chat 2
        Gear.commonSetup(); // chat 3
        Woodworks.commonSetup(); // chat 4
        Mining.commonSetup(); // chat 5
        Tiers.commonSetup(); // chat 6
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        Fibre.registerCapabilities(event); // chat 1
        Textile.registerCapabilities(event); // chat 2
        Gear.registerCapabilities(event); // chat 3
        Woodworks.registerCapabilities(event); // chat 4
        Mining.registerCapabilities(event); // chat 5
        Tiers.registerCapabilities(event); // chat 6
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        items.addAll(Fibre.tabItems()); // chat 1
        items.addAll(Textile.tabItems()); // chat 2
        items.addAll(Gear.tabItems()); // chat 3
        items.addAll(Woodworks.tabItems()); // chat 4
        items.addAll(Mining.tabItems()); // chat 5
        items.addAll(Tiers.tabItems()); // chat 6
        return items;
    }
}
