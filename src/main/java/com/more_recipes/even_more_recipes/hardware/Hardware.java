package com.more_recipes.even_more_recipes.hardware;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.hardware.coil.CoilWinders;
import com.more_recipes.even_more_recipes.hardware.kinetic.HardwareKinetic;
import com.more_recipes.even_more_recipes.hardware.nailgun.NailGuns;
import com.more_recipes.even_more_recipes.hardware.storage.HardwareStorage;
import com.more_recipes.even_more_recipes.hardware.structural.HardwareStructural;
import com.more_recipes.even_more_recipes.hardware.tools.HardwareTools;
import com.more_recipes.even_more_recipes.hardware.upgrade.MachineUpgrades;
import com.more_recipes.even_more_recipes.hardware.wiring.HardwareWiring;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * The Hardware update: small parts (wire, springs, bushings, bearings, bolts, brass gears) that feed new machines,
 * upgrades, nail guns and storage. This holder owns the shared parts and the hook points; every sub-system has its
 * own sub-holder, hooked in with ONE line in each method below (and one in {@code client/HardwareClient}).
 */
public final class Hardware {

    /** Tag {@code c:wires/copper}. */
    public static final DeferredItem<Item> COPPER_WIRE =
        CreateEvenMoreRecipes.ITEMS.registerSimpleItem("copper_wire");
    /** Tag {@code c:wires/gold}. */
    public static final DeferredItem<Item> GOLD_WIRE =
        CreateEvenMoreRecipes.ITEMS.registerSimpleItem("gold_wire");
    /** Tag {@code c:springs/iron}. */
    public static final DeferredItem<Item> IRON_SPRING =
        CreateEvenMoreRecipes.ITEMS.registerSimpleItem("iron_spring");
    /** Tag {@code c:springs/steel}. */
    public static final DeferredItem<Item> STEEL_SPRING =
        CreateEvenMoreRecipes.ITEMS.registerSimpleItem("steel_spring");
    /** Bronze sleeve bushing. */
    public static final DeferredItem<Item> BRONZE_BUSHING =
        CreateEvenMoreRecipes.ITEMS.registerSimpleItem("bronze_bushing");
    /** Ring of steel balls. */
    public static final DeferredItem<Item> STEEL_BALL_BEARING =
        CreateEvenMoreRecipes.ITEMS.registerSimpleItem("steel_ball_bearing");
    /** Tag {@code c:bolts/steel}. */
    public static final DeferredItem<Item> STEEL_BOLTS =
        CreateEvenMoreRecipes.ITEMS.registerSimpleItem("steel_bolts");
    /** Tag {@code c:gears/brass}. */
    public static final DeferredItem<Item> BRASS_GEAR =
        CreateEvenMoreRecipes.ITEMS.registerSimpleItem("brass_gear");

    private Hardware() {}

    /** Called from the mod constructor: loading the holders adds their blocks, items and block entities. */
    public static void init() {
        CoilWinders.init();
        MachineUpgrades.init();
        NailGuns.init();
        HardwareStorage.init();
        HardwareStructural.init();
        HardwareKinetic.init();
        HardwareWiring.init();
        HardwareTools.init();
        com.more_recipes.even_more_recipes.quartz.tuning.TuningCrystals.init();
    }

    /** Called from the mod constructor: our own registers (recipe types and serializers, ...). */
    public static void register(IEventBus modEventBus) {
        CoilWinders.register(modEventBus);
        MachineUpgrades.register(modEventBus);
        NailGuns.register(modEventBus);
        HardwareStorage.register(modEventBus);
        HardwareStructural.register(modEventBus);
        HardwareKinetic.register(modEventBus);
        HardwareWiring.register(modEventBus);
        HardwareTools.register(modEventBus);
        com.more_recipes.even_more_recipes.quartz.tuning.TuningCrystals.register(modEventBus);
    }

    /** Common setup, inside {@code enqueueWork}: stress values, Display Sources, ... */
    public static void commonSetup() {
        CoilWinders.commonSetup();
        MachineUpgrades.commonSetup();
        NailGuns.commonSetup();
        HardwareStorage.commonSetup();
        HardwareStructural.commonSetup();
        HardwareKinetic.commonSetup();
        HardwareWiring.commonSetup();
        HardwareTools.commonSetup();
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        CoilWinders.registerCapabilities(event);
        MachineUpgrades.registerCapabilities(event);
        NailGuns.registerCapabilities(event);
        HardwareStorage.registerCapabilities(event);
        HardwareStructural.registerCapabilities(event);
        HardwareKinetic.registerCapabilities(event);
        HardwareWiring.registerCapabilities(event);
        HardwareTools.registerCapabilities(event);
    }

    /** Creative tab entries (Create's base tab), in order. */
    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        items.add(COPPER_WIRE.toStack());
        items.add(GOLD_WIRE.toStack());
        items.add(IRON_SPRING.toStack());
        items.add(STEEL_SPRING.toStack());
        items.add(BRONZE_BUSHING.toStack());
        items.add(STEEL_BALL_BEARING.toStack());
        items.add(STEEL_BOLTS.toStack());
        items.add(BRASS_GEAR.toStack());
        items.addAll(CoilWinders.tabItems());
        items.addAll(MachineUpgrades.tabItems());
        com.more_recipes.even_more_recipes.hardware.upgrade.GeneratedUpgrades.ITEMS.forEach(item -> items.add(item.toStack())); // tools/tables/upgrades_table.py
        com.more_recipes.even_more_recipes.fitting.GeneratedFittings.ITEMS.forEach(item -> items.add(item.toStack())); // tools/tables/fittings_table.py
        items.addAll(com.more_recipes.even_more_recipes.quartz.tuning.TuningCrystals.tabItems());
        items.addAll(NailGuns.tabItems());
        items.addAll(HardwareStorage.tabItems());
        items.addAll(HardwareStructural.tabItems());
        items.addAll(HardwareKinetic.tabItems());
        items.addAll(HardwareWiring.tabItems());
        items.addAll(HardwareTools.tabItems());
        return items;
    }
}
