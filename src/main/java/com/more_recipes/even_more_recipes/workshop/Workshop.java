package com.more_recipes.even_more_recipes.workshop;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.workshop.loom.Looms;
import com.more_recipes.even_more_recipes.drying.Drying;
import com.more_recipes.even_more_recipes.workshop.bellows.Bellows;
import com.more_recipes.even_more_recipes.workshop.composter.ComposterDrums;
import com.more_recipes.even_more_recipes.workshop.fisher.Fishers;
import com.more_recipes.even_more_recipes.workshop.coke_oven.CokeOvens;
import com.more_recipes.even_more_recipes.workshop.honey.HoneyExtractors;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
import com.more_recipes.even_more_recipes.workshop.oil_press.OilPresses;
import com.more_recipes.even_more_recipes.workshop.sifter.Sifters;
import com.more_recipes.even_more_recipes.workshop.vacuum.ItemVacuums;
import com.more_recipes.even_more_recipes.workshop.trip_hammer.TripHammers;
import com.more_recipes.even_more_recipes.workshop.trip_hammer.HammerTiers;
import com.more_recipes.even_more_recipes.workshop.grinding.GrindingWheels;

import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * The Workshop update: early and mid-game Millstone-style machines on a shared base ({@code workshop/machine/}), their
 * fluids ({@link WorkshopFluids}) and liquid Blaze Burner fuel ({@link BurnerFluidFuel}).
 * <p>
 * Every machine lives in its own sub-package with a sub-holder (e.g. {@code oil_press/OilPresses}) and is hooked in
 * here with ONE line in each method below (and one in {@code client/WorkshopClient}), so parallel work on different
 * machines only ever adds lines.
 */
public final class Workshop {

    private Workshop() {}

    /** Called from the mod constructor: loading the holders adds their fluids, blocks, items, block entities and recipe types. */
    public static void init() {
        WorkshopFluids.init();
        OilPresses.init();
        Sifters.init();
        Looms.init();
        Bellows.init();
        HoneyExtractors.init();
        ItemVacuums.init();
        TripHammers.init();
        ComposterDrums.init();
        Fishers.init();
        CokeOvens.init();
        GrindingWheels.init();
        HammerTiers.init();
    }

    /** Called from the mod constructor: our own registers (recipe types and serializers, Mechanical Arm points). */
    public static void register(IEventBus modEventBus) {
        WorkshopRecipeType.register(modEventBus);
        WorkshopMachines.register(modEventBus);
        Drying.register(modEventBus);
        HoneyExtractors.register(modEventBus);
        TripHammers.register(modEventBus);
        CokeOvens.register(modEventBus);
        HammerTiers.register(modEventBus);
    }

    /** Common setup, inside {@code enqueueWork}: stress values, burner fuels, Display Sources. */
    public static void commonSetup() {
        // Plant Oil: 100 mB keep a Blaze Burner Kindled for 400 ticks.
        BurnerFluidFuel.register(WorkshopFluids.PLANT_OIL.source(), 100, 400);
        OilPresses.commonSetup();
        Sifters.commonSetup();
        Looms.commonSetup();
        Bellows.commonSetup();
        HoneyExtractors.commonSetup();
        ItemVacuums.commonSetup();
        TripHammers.commonSetup();
        ComposterDrums.commonSetup();
        Fishers.commonSetup();
        CokeOvens.commonSetup();
        HammerTiers.commonSetup();
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        BurnerFluidFuel.registerCapabilities(event);
        OilPresses.registerCapabilities(event);
        Sifters.registerCapabilities(event);
        Looms.registerCapabilities(event);
        Bellows.registerCapabilities(event);
        HoneyExtractors.registerCapabilities(event);
        ItemVacuums.registerCapabilities(event);
        TripHammers.registerCapabilities(event);
        ComposterDrums.registerCapabilities(event);
        Fishers.registerCapabilities(event);
        CokeOvens.registerCapabilities(event);
        HammerTiers.registerCapabilities(event);
    }

    /** Creative tab entries (Create's base tab), in order. */
    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        items.addAll(OilPresses.tabItems());
        items.addAll(Sifters.tabItems());
        items.addAll(Looms.tabItems());
        items.addAll(Bellows.tabItems());
        items.addAll(HoneyExtractors.tabItems());
        items.addAll(ItemVacuums.tabItems());
        items.addAll(TripHammers.tabItems());
        items.addAll(ComposterDrums.tabItems());
        items.addAll(Fishers.tabItems());
        items.addAll(CokeOvens.tabItems());
        items.addAll(GrindingWheels.tabItems());
        items.addAll(HammerTiers.tabItems());
        return items;
    }
}
