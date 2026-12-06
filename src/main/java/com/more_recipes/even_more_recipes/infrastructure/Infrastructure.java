package com.more_recipes.even_more_recipes.infrastructure;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * The Infrastructure update: working Bronze, Cast Iron and Steel infrastructure blocks (gauges, sprinklers, hydrants,
 * alarms, blast doors, silos, smokestacks, ...) and their decor. See {@code guide/systems/infrastructure.md}.
 *
 * Every stage has its own sub-package and sub-holder, hooked in with ONE line per method below, directly under its own
 * comment (keep the blank line after it), so parallel branches only add lines. A stage never reads another stage's
 * Java fields: it refers to the other stage's blocks and items by id or tag.
 */
public final class Infrastructure {

    private Infrastructure() {}

    /** Called from the mod constructor: loading the holders adds their blocks, items and block entities. */
    public static void init() {
        // I1 Bronze Casing
        com.more_recipes.even_more_recipes.infrastructure.casing.BronzeCasing.init();

        // I2 Fluid Instruments
        com.more_recipes.even_more_recipes.infrastructure.instruments.Instruments.init();

        // I3 Water Devices
        com.more_recipes.even_more_recipes.infrastructure.water.WaterDevices.init();

        // I4 Signals
        com.more_recipes.even_more_recipes.infrastructure.signals.Signals.init();

        // I5 Cast Iron Utilities
        com.more_recipes.even_more_recipes.infrastructure.utility.Utilities.init();

        // I6 Heavy Steel
        com.more_recipes.even_more_recipes.infrastructure.heavy.HeavySteel.init();

        // I7 Storage
        com.more_recipes.even_more_recipes.infrastructure.storage.InfraStorage.init();

        // I8 Smokestacks
        com.more_recipes.even_more_recipes.infrastructure.smokestack.Smokestacks.init();

        // I9 Classic Decor (Bronze, Cast Iron)
        com.more_recipes.even_more_recipes.infrastructure.decor.classic.ClassicDecor.init();

        // I10 Modern Decor (Steel, paint)
        com.more_recipes.even_more_recipes.infrastructure.decor.modern.ModernDecor.init();

        // I11 Fabrication routes

        // I12 Advancements

        // I13 Ponder

        // I14 Mixin hooks (Opus)

    }

    /** Called from the mod constructor: our own registers (Display Sources, sounds, triggers, ...). */
    public static void register(IEventBus modEventBus) {
        // I1 Bronze Casing

        // I2 Fluid Instruments
        com.more_recipes.even_more_recipes.infrastructure.instruments.Instruments.register(modEventBus);

        // I3 Water Devices

        // I4 Signals
        com.more_recipes.even_more_recipes.infrastructure.signals.Signals.register(modEventBus);

        // I5 Cast Iron Utilities

        // I6 Heavy Steel
        com.more_recipes.even_more_recipes.infrastructure.heavy.HeavySteel.register(modEventBus);

        // I7 Storage
        com.more_recipes.even_more_recipes.infrastructure.storage.InfraStorage.register(modEventBus);

        // I8 Smokestacks

        // I9 Classic Decor (Bronze, Cast Iron)

        // I10 Modern Decor (Steel, paint)

        // I11 Fabrication routes

        // I12 Advancements
        com.more_recipes.even_more_recipes.infrastructure.InfrastructureAdvancements.register(modEventBus);

        // I13 Ponder

        // I14 Mixin hooks (Opus)

    }

    /** Common setup, inside {@code enqueueWork}: stress values, BoilerHeater, Display Sources, mounted storage. */
    public static void commonSetup() {
        // I1 Bronze Casing
        com.more_recipes.even_more_recipes.infrastructure.casing.BronzeCasing.commonSetup();

        // I2 Fluid Instruments
        com.more_recipes.even_more_recipes.infrastructure.instruments.Instruments.commonSetup();

        // I3 Water Devices

        // I4 Signals

        // I5 Cast Iron Utilities
        com.more_recipes.even_more_recipes.infrastructure.utility.Utilities.commonSetup();

        // I6 Heavy Steel
        com.more_recipes.even_more_recipes.infrastructure.heavy.HeavySteel.commonSetup();

        // I7 Storage
        com.more_recipes.even_more_recipes.infrastructure.storage.InfraStorage.commonSetup();

        // I8 Smokestacks

        // I9 Classic Decor (Bronze, Cast Iron)

        // I10 Modern Decor (Steel, paint)

        // I11 Fabrication routes

        // I12 Advancements

        // I13 Ponder

        // I14 Mixin hooks (Opus)

    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        // I1 Bronze Casing

        // I2 Fluid Instruments
        com.more_recipes.even_more_recipes.infrastructure.instruments.Instruments.registerCapabilities(event);

        // I3 Water Devices
        com.more_recipes.even_more_recipes.infrastructure.water.WaterDevices.registerCapabilities(event);

        // I4 Signals

        // I5 Cast Iron Utilities
        com.more_recipes.even_more_recipes.infrastructure.utility.Utilities.registerCapabilities(event);

        // I6 Heavy Steel

        // I7 Storage
        com.more_recipes.even_more_recipes.infrastructure.storage.InfraStorage.registerCapabilities(event);

        // I8 Smokestacks

        // I9 Classic Decor (Bronze, Cast Iron)

        // I10 Modern Decor (Steel, paint)

        // I11 Fabrication routes

        // I12 Advancements

        // I13 Ponder

        // I14 Mixin hooks (Opus)

    }

    /** Creative tab entries (Create's base tab), in order. */
    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        // I1 Bronze Casing
        com.more_recipes.even_more_recipes.infrastructure.casing.BronzeCasing.tabItems(items);

        // I2 Fluid Instruments
        com.more_recipes.even_more_recipes.infrastructure.instruments.Instruments.tabItems(items);

        // I3 Water Devices
        com.more_recipes.even_more_recipes.infrastructure.water.WaterDevices.tabItems(items);

        // I4 Signals
        com.more_recipes.even_more_recipes.infrastructure.signals.Signals.tabItems(items);

        // I5 Cast Iron Utilities
        com.more_recipes.even_more_recipes.infrastructure.utility.Utilities.tabItems(items);

        // I6 Heavy Steel
        com.more_recipes.even_more_recipes.infrastructure.heavy.HeavySteel.tabItems(items);

        // I7 Storage
        com.more_recipes.even_more_recipes.infrastructure.storage.InfraStorage.tabItems(items);

        // I8 Smokestacks
        com.more_recipes.even_more_recipes.infrastructure.smokestack.Smokestacks.tabItems(items);

        // I9 Classic Decor (Bronze, Cast Iron)
        items.addAll(com.more_recipes.even_more_recipes.infrastructure.decor.classic.ClassicDecor.tabItems());

        // I10 Modern Decor (Steel, paint)
        items.addAll(com.more_recipes.even_more_recipes.infrastructure.decor.modern.ModernDecor.tabItems());

        // I11 Fabrication routes

        // I12 Advancements

        // I13 Ponder

        // I14 Mixin hooks (Opus)

        return items;
    }
}
