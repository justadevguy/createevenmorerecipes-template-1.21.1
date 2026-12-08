package com.more_recipes.even_more_recipes.millworks;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.millworks.water.fountain.FountainWorks;

import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * The Millworks update: industrial blocks in Cast Iron (steam, gas, kitchen, mills, railway, town), Bronze (weather,
 * water, pneumatics) and Steel (logistics, railway, power). See {@code guide/systems/millworks.md}.
 *
 * Every stage has its own sub-package and sub-holder, hooked in with ONE line per method below, directly under its own
 * comment (keep the blank line after it), so parallel branches only add lines. A stage never reads another stage's
 * Java fields: it refers to the other stage's blocks and items by id or tag. Shared APIs live in {@code millworks/api/}.
 */
public final class Millworks {

    private Millworks() {}

    /** Called from the mod constructor: loading the holders adds their blocks, items and block entities. */
    public static void init() {
        // M1 Steam
        com.more_recipes.even_more_recipes.millworks.steam.SteamWorks.init();

        // M2 Gas and Fire
        com.more_recipes.even_more_recipes.millworks.gas.GasWorks.init();

        // M3 Kitchen
        com.more_recipes.even_more_recipes.millworks.kitchen.KitchenWorks.init();

        // M4 Mills
        com.more_recipes.even_more_recipes.millworks.mills.MillMachines.init();

        // M5a Water
        com.more_recipes.even_more_recipes.millworks.water.WaterWorks.init();

        // M5b Fountains
        FountainWorks.init();

        // M6a Tracks
        com.more_recipes.even_more_recipes.millworks.track.MillTracks.init();

        // M6b Railway
        com.more_recipes.even_more_recipes.millworks.railway.RailWorks.init();

        // M7a Pneumatics
        com.more_recipes.even_more_recipes.millworks.pneumatic.Pneumatics.init();

        // M7b Conveyance
        com.more_recipes.even_more_recipes.millworks.conveyance.Conveyance.init();

        // M8 Storage
        com.more_recipes.even_more_recipes.millworks.storage.MillStorage.init();

        // M9 Instruments
        com.more_recipes.even_more_recipes.millworks.instruments.MillInstruments.init();

        // M10 Kinetic
        com.more_recipes.even_more_recipes.millworks.kinetic.MillKinetics.init();

        // M11 Fabrication routes

        // M12 Advancements

        // M13 Ponder

        // M14 Mixin hooks (Opus)

    }

    /** Called from the mod constructor: our own registers (recipe types, Display Sources, menus, triggers, ...). */
    public static void register(IEventBus modEventBus) {
        // M1 Steam
        com.more_recipes.even_more_recipes.millworks.steam.SteamWorks.register(modEventBus);

        // M2 Gas and Fire
        com.more_recipes.even_more_recipes.millworks.gas.GasWorks.register(modEventBus);

        // M3 Kitchen
        com.more_recipes.even_more_recipes.millworks.kitchen.KitchenWorks.register(modEventBus);

        // M4 Mills

        // M5a Water
        com.more_recipes.even_more_recipes.millworks.water.WaterWorks.register(modEventBus);

        // M5b Fountains

        // M6a Tracks

        // M6b Railway

        // M7a Pneumatics
        com.more_recipes.even_more_recipes.millworks.pneumatic.Pneumatics.register(modEventBus);

        // M7b Conveyance
        com.more_recipes.even_more_recipes.millworks.conveyance.Conveyance.register(modEventBus);

        // M8 Storage
        com.more_recipes.even_more_recipes.millworks.storage.MillStorage.register(modEventBus);

        // M9 Instruments
        com.more_recipes.even_more_recipes.millworks.instruments.MillInstruments.register(modEventBus);

        // M10 Kinetic
        com.more_recipes.even_more_recipes.millworks.kinetic.MillKinetics.register(modEventBus);

        // M11 Fabrication routes

        // M12 Advancements

        // M13 Ponder

        // M14 Mixin hooks (Opus)

    }

    /** Common setup, inside {@code enqueueWork}: stress values, BoilerHeater, Display Sources, mounted storage. */
    public static void commonSetup() {
        // M1 Steam
        com.more_recipes.even_more_recipes.millworks.steam.SteamWorks.commonSetup();

        // M2 Gas and Fire
        com.more_recipes.even_more_recipes.millworks.gas.GasWorks.commonSetup();

        // M3 Kitchen
        com.more_recipes.even_more_recipes.millworks.kitchen.KitchenWorks.commonSetup();

        // M4 Mills
        com.more_recipes.even_more_recipes.millworks.mills.MillMachines.commonSetup();

        // M5a Water
        com.more_recipes.even_more_recipes.millworks.water.WaterWorks.commonSetup();

        // M5b Fountains
        FountainWorks.commonSetup();

        // M6a Tracks

        // M6b Railway

        // M7a Pneumatics
        com.more_recipes.even_more_recipes.millworks.pneumatic.Pneumatics.commonSetup();

        // M7b Conveyance
        com.more_recipes.even_more_recipes.millworks.conveyance.Conveyance.commonSetup();

        // M8 Storage
        com.more_recipes.even_more_recipes.millworks.storage.MillStorage.commonSetup();

        // M9 Instruments
        com.more_recipes.even_more_recipes.millworks.instruments.MillInstruments.commonSetup();

        // M10 Kinetic
        com.more_recipes.even_more_recipes.millworks.kinetic.MillKinetics.commonSetup();

        // M11 Fabrication routes

        // M12 Advancements

        // M13 Ponder

        // M14 Mixin hooks (Opus)

    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        // M1 Steam
        com.more_recipes.even_more_recipes.millworks.steam.SteamWorks.registerCapabilities(event);

        // M2 Gas and Fire
        com.more_recipes.even_more_recipes.millworks.gas.GasWorks.registerCapabilities(event);

        // M3 Kitchen
        com.more_recipes.even_more_recipes.millworks.kitchen.KitchenWorks.registerCapabilities(event);

        // M4 Mills
        com.more_recipes.even_more_recipes.millworks.mills.MillMachines.registerCapabilities(event);

        // M5a Water
        com.more_recipes.even_more_recipes.millworks.water.WaterWorks.registerCapabilities(event);

        // M5b Fountains
        FountainWorks.registerCapabilities(event);

        // M6a Tracks

        // M6b Railway
        com.more_recipes.even_more_recipes.millworks.railway.RailWorks.registerCapabilities(event);

        // M7a Pneumatics

        // M7b Conveyance
        com.more_recipes.even_more_recipes.millworks.conveyance.Conveyance.registerCapabilities(event);

        // M8 Storage
        com.more_recipes.even_more_recipes.millworks.storage.MillStorage.registerCapabilities(event);

        // M9 Instruments
        com.more_recipes.even_more_recipes.millworks.instruments.MillInstruments.registerCapabilities(event);

        // M10 Kinetic

        // M11 Fabrication routes

        // M12 Advancements

        // M13 Ponder

        // M14 Mixin hooks (Opus)

    }

    /** Creative tab entries (Create's base tab), in order. */
    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        // M1 Steam
        items.addAll(com.more_recipes.even_more_recipes.millworks.steam.SteamWorks.tabItems());

        // M2 Gas and Fire
        items.addAll(com.more_recipes.even_more_recipes.millworks.gas.GasWorks.tabItems());

        // M3 Kitchen
        items.addAll(com.more_recipes.even_more_recipes.millworks.kitchen.KitchenWorks.tabItems());

        // M4 Mills
        items.addAll(com.more_recipes.even_more_recipes.millworks.mills.MillMachines.tabItems());

        // M5a Water
        items.addAll(com.more_recipes.even_more_recipes.millworks.water.WaterWorks.tabItems());

        // M5b Fountains
        items.addAll(FountainWorks.tabItems());

        // M6a Tracks
        com.more_recipes.even_more_recipes.millworks.track.MillTracks.tabItems(items);

        // M6b Railway
        com.more_recipes.even_more_recipes.millworks.railway.RailWorks.tabItems(items);

        // M7a Pneumatics
        com.more_recipes.even_more_recipes.millworks.pneumatic.Pneumatics.tabItems(items);

        // M7b Conveyance
        com.more_recipes.even_more_recipes.millworks.conveyance.Conveyance.tabItems(items);

        // M8 Storage
        com.more_recipes.even_more_recipes.millworks.storage.MillStorage.tabItems(items);

        // M9 Instruments
        com.more_recipes.even_more_recipes.millworks.instruments.MillInstruments.tabItems(items);

        // M10 Kinetic
        items.addAll(com.more_recipes.even_more_recipes.millworks.kinetic.MillKinetics.tabItems());

        // M11 Fabrication routes

        // M12 Advancements

        // M13 Ponder

        // M14 Mixin hooks (Opus)

        return items;
    }
}
