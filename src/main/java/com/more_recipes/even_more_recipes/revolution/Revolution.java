package com.more_recipes.even_more_recipes.revolution;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.kinetic.combustion.CombustionFluidFuel;
import com.more_recipes.even_more_recipes.revolution.bronze.BronzeMachines;
import com.more_recipes.even_more_recipes.revolution.cast_iron.CastIronMachines;
import com.more_recipes.even_more_recipes.revolution.drafting.DraftingTables;
import com.more_recipes.even_more_recipes.revolution.power.SteelPower;
import com.more_recipes.even_more_recipes.revolution.steel.SteelManufacturing;
import com.more_recipes.even_more_recipes.revolution.tiers.RevolutionTiers;
import com.more_recipes.even_more_recipes.workshop.BurnerFluidFuel;

import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * The Industrial Revolution update: Casting & Industrial mechanisms, Bronze-through-Steel continuous
 * processing, automated manufacturing, steam/heat recovery, and factory control.
 * Every stage hooks one line per method below (and in {@code RevolutionClient} / {@code RevolutionJEI}).
 */
public final class Revolution {

    private Revolution() {}

    public static void init() {
        // R0 Foundation & mechanisms
        RevolutionFluids.init();
        RevolutionItems.init();
        DraftingTables.init();
        // R1 Bronze machines
        BronzeMachines.init();
        // R2 Cast Iron machines
        CastIronMachines.init();
        // R3 Steel manufacturing machines
        SteelManufacturing.init();
        // R4 Steel power & control
        SteelPower.init();
        // R5 Compressed & Parallel tiers
        RevolutionTiers.init();
    }

    public static void register(IEventBus modEventBus) {
        // R0 Foundation & mechanisms
        RevolutionItems.register(modEventBus);
    }

    public static void commonSetup() {
        // R0 Producer Gas fuel registration (BurnerFluidFuel + CombustionFluidFuel)
        BurnerFluidFuel.register(RevolutionFluids.PRODUCER_GAS.source(), 100, 600);
        CombustionFluidFuel.register(RevolutionFluids.PRODUCER_GAS.source(), 18, false);
        // R1 Bronze machines
        BronzeMachines.commonSetup();
        // R2 Cast Iron machines
        CastIronMachines.commonSetup();
        // R3 Steel manufacturing machines
        SteelManufacturing.commonSetup();
        // R4 Steel power & control
        SteelPower.commonSetup();
        // R5 Compressed & Parallel tiers
        RevolutionTiers.commonSetup();
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        BronzeMachines.registerCapabilities(event);
        CastIronMachines.registerCapabilities(event);
        SteelManufacturing.registerCapabilities(event);
        SteelPower.registerCapabilities(event);
        RevolutionTiers.registerCapabilities(event);
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        items.addAll(RevolutionItems.tabItems());
        items.addAll(DraftingTables.tabItems());
        items.addAll(BronzeMachines.tabItems());
        items.addAll(CastIronMachines.tabItems());
        items.addAll(SteelManufacturing.tabItems());
        items.addAll(SteelPower.tabItems());
        items.addAll(RevolutionTiers.tabItems());
        return items;
    }
}
