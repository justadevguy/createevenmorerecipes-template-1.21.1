package com.more_recipes.even_more_recipes.homestead;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Homestead & Frontier Expansion: early-game (Stage 1 -> Stage 1.5, pre-Bronze) rustic kinetics,
 * prospecting & panning, field kitchen & preservation, dairy & solar salt, herbalism & tool honing,
 * outpost storage, frontier traversal, lighting & flares, homestead decor, and surveyor tools.
 *
 * Each stage lives in its own sub-package with a single-line hook per method below.
 */
public final class Homestead {

    private Homestead() {}

    /** Called from the mod constructor: loads sub-holders so DeferredRegisters receive entries. */
    public static void init() {
        // H1 Materials & Core
        com.more_recipes.even_more_recipes.homestead.materials.HomesteadMaterials.init();
        // H2 Rustic Kinetics
        com.more_recipes.even_more_recipes.homestead.kinetics.HomesteadKinetics.init();
        // H3 Prospecting & Panning
        com.more_recipes.even_more_recipes.homestead.prospecting.HomesteadProspecting.init();
        // H4 Early Blasting & Rail Transport
        com.more_recipes.even_more_recipes.homestead.mining.HomesteadMining.init();
        // H5 Field Kitchen & Preservation
        com.more_recipes.even_more_recipes.homestead.kitchen.HomesteadKitchen.init();
        // H6 Dairy & Solar Salt
        com.more_recipes.even_more_recipes.homestead.dairy.HomesteadDairy.init();
        // H7 Herbalism & Tool Maintenance
        com.more_recipes.even_more_recipes.homestead.herbalism.HomesteadHerbalism.init();
        // H8 Outpost Storage & Fluids
        com.more_recipes.even_more_recipes.homestead.storage.HomesteadStorage.init();
        // H9 Frontier Traversal
        com.more_recipes.even_more_recipes.homestead.traversal.HomesteadTraversal.init();
        // H10 Lighting & Signal Flares
        com.more_recipes.even_more_recipes.homestead.lighting.HomesteadLighting.init();
        // H11 Homestead Architecture & Decor
        com.more_recipes.even_more_recipes.homestead.decor.HomesteadDecor.init();
        // H12 Surveyor's Kit
        com.more_recipes.even_more_recipes.homestead.surveyor.HomesteadSurveyor.init();
    }

    /** Called from the mod constructor: registers custom registers (triggers, data components, recipe types, entities). */
    public static void register(IEventBus modEventBus) {
        HomesteadAdvancements.register(modEventBus);
        // H1 Materials & Core
        com.more_recipes.even_more_recipes.homestead.materials.HomesteadMaterials.register(modEventBus);
        // H2 Rustic Kinetics
        // H3 Prospecting & Panning
        // H4 Early Blasting & Rail Transport
        com.more_recipes.even_more_recipes.homestead.mining.HomesteadMining.register(modEventBus);
        // H5 Field Kitchen & Preservation
        // H6 Dairy & Solar Salt
        // H7 Herbalism & Tool Maintenance
        // H8 Outpost Storage & Fluids
        // H9 Frontier Traversal
        com.more_recipes.even_more_recipes.homestead.traversal.HomesteadTraversal.register(modEventBus);
        // H10 Lighting & Signal Flares
        // H11 Homestead Architecture & Decor
        // H12 Surveyor's Kit
    }

    /** Common setup inside {@code enqueueWork}: stress, capacities, display sources, arm points. */
    public static void commonSetup() {
        // H1 Materials & Core
        com.more_recipes.even_more_recipes.homestead.materials.HomesteadMaterials.commonSetup();
        // H2 Rustic Kinetics
        com.more_recipes.even_more_recipes.homestead.kinetics.HomesteadKinetics.commonSetup();
        // H3 Prospecting & Panning
        com.more_recipes.even_more_recipes.homestead.prospecting.HomesteadProspecting.commonSetup();
        // H4 Early Blasting & Rail Transport
        // H5 Field Kitchen & Preservation
        com.more_recipes.even_more_recipes.homestead.kitchen.HomesteadKitchen.commonSetup();
        // H6 Dairy & Solar Salt
        com.more_recipes.even_more_recipes.homestead.dairy.HomesteadDairy.commonSetup();
        // H7 Herbalism & Tool Maintenance
        com.more_recipes.even_more_recipes.homestead.herbalism.HomesteadHerbalism.commonSetup();
        // H8 Outpost Storage & Fluids
        // H9 Frontier Traversal
        // H10 Lighting & Signal Flares
        // H11 Homestead Architecture & Decor
        // H12 Surveyor's Kit
    }

    /** Capabilities for blocks and entities. */
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        // H2 Rustic Kinetics
        // H3 Prospecting & Panning
        com.more_recipes.even_more_recipes.homestead.prospecting.HomesteadProspecting.registerCapabilities(event);
        // H5 Field Kitchen & Preservation
        com.more_recipes.even_more_recipes.homestead.kitchen.HomesteadKitchen.registerCapabilities(event);
        // H6 Dairy & Solar Salt
        com.more_recipes.even_more_recipes.homestead.dairy.HomesteadDairy.registerCapabilities(event);
        // H8 Outpost Storage & Fluids
        com.more_recipes.even_more_recipes.homestead.storage.HomesteadStorage.registerCapabilities(event);
    }

    /** Creative tab items in Create's base tab. */
    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        // H1 Materials & Core
        com.more_recipes.even_more_recipes.homestead.materials.HomesteadMaterials.tabItems(items);
        // H2 Rustic Kinetics
        com.more_recipes.even_more_recipes.homestead.kinetics.HomesteadKinetics.tabItems(items);
        // H3 Prospecting & Panning
        com.more_recipes.even_more_recipes.homestead.prospecting.HomesteadProspecting.tabItems(items);
        // H4 Early Blasting & Rail Transport
        com.more_recipes.even_more_recipes.homestead.mining.HomesteadMining.tabItems(items);
        // H5 Field Kitchen & Preservation
        com.more_recipes.even_more_recipes.homestead.kitchen.HomesteadKitchen.tabItems(items);
        // H6 Dairy & Solar Salt
        com.more_recipes.even_more_recipes.homestead.dairy.HomesteadDairy.tabItems(items);
        // H7 Herbalism & Tool Maintenance
        com.more_recipes.even_more_recipes.homestead.herbalism.HomesteadHerbalism.tabItems(items);
        // H8 Outpost Storage & Fluids
        com.more_recipes.even_more_recipes.homestead.storage.HomesteadStorage.tabItems(items);
        // H9 Frontier Traversal
        com.more_recipes.even_more_recipes.homestead.traversal.HomesteadTraversal.tabItems(items);
        // H10 Lighting & Signal Flares
        com.more_recipes.even_more_recipes.homestead.lighting.HomesteadLighting.tabItems(items);
        // H11 Homestead Architecture & Decor
        com.more_recipes.even_more_recipes.homestead.decor.HomesteadDecor.tabItems(items);
        // H12 Surveyor's Kit
        com.more_recipes.even_more_recipes.homestead.surveyor.HomesteadSurveyor.tabItems(items);
        return items;
    }
}
