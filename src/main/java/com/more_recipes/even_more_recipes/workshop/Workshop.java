package com.more_recipes.even_more_recipes.workshop;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.workshop.fisher.FisherDisplaySource;
import com.more_recipes.even_more_recipes.workshop.loom.Looms;
import com.more_recipes.even_more_recipes.workshop.meshes.MeshCoatings;
import com.more_recipes.even_more_recipes.workshop.meshes.MeshUpkeep;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineDisplaySource;
import com.more_recipes.even_more_recipes.workshop.vacuum.ItemVacuumDisplaySource;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.registry.CreateRegistries;
import com.more_recipes.even_more_recipes.drying.Drying;
import com.more_recipes.even_more_recipes.workshop.bellows.Bellows;
import com.more_recipes.even_more_recipes.workshop.composter.ComposterDrums;
import com.more_recipes.even_more_recipes.workshop.fisher.Fishers;
import com.more_recipes.even_more_recipes.workshop.coke_oven.CokeOvens;
import com.more_recipes.even_more_recipes.workshop.honey.HoneyExtractors;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
import com.more_recipes.even_more_recipes.workshop.machine.kit.MachineKit;
import com.more_recipes.even_more_recipes.workshop.oil_press.OilPresses;
import com.more_recipes.even_more_recipes.workshop.gravel.GravelSupply;
import com.more_recipes.even_more_recipes.workshop.gravel.Gravels;
import com.more_recipes.even_more_recipes.workshop.sifter.Sifters;
import com.more_recipes.even_more_recipes.workshop.vacuum.ItemVacuums;
import com.more_recipes.even_more_recipes.workshop.trip_hammer.TripHammers;
import com.more_recipes.even_more_recipes.workshop.trip_hammer.HammerTiers;
import com.more_recipes.even_more_recipes.workshop.grinding.GrindingWheels;

import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import com.more_recipes.even_more_recipes.workshop.screening.Screening;
import com.more_recipes.even_more_recipes.workshop.soil.SoilLife;

/**
 * The Workshop update: early and mid-game Millstone-style machines on a shared base ({@code workshop/machine/}), their
 * fluids ({@link WorkshopFluids}) and liquid Blaze Burner fuel ({@link BurnerFluidFuel}).
 * <p>
 * Every machine lives in its own sub-package with a sub-holder (e.g. {@code oil_press/OilPresses}) and is hooked in
 * here with ONE line in each method below (and one in {@code client/WorkshopClient}), so parallel work on different
 * machines only ever adds lines.
 */
public final class Workshop {

    // ---- Display Sources (the Coke Oven has its own, in CokeOvens) ------------------------------------------------

    public static final DeferredRegister<DisplaySource> DISPLAY_SOURCES =
        DeferredRegister.create(CreateRegistries.DISPLAY_SOURCE, CreateEvenMoreRecipes.MODID);
    /** Every machine on the {@code WorkshopMachineBlockEntity} base. */
    public static final DeferredHolder<DisplaySource, WorkshopMachineDisplaySource> MACHINE_DISPLAY_SOURCE =
        DISPLAY_SOURCES.register("workshop_machine", WorkshopMachineDisplaySource::new);
    public static final DeferredHolder<DisplaySource, FisherDisplaySource> FISHER_DISPLAY_SOURCE =
        DISPLAY_SOURCES.register("fisher", FisherDisplaySource::new);
    public static final DeferredHolder<DisplaySource, ItemVacuumDisplaySource> VACUUM_DISPLAY_SOURCE =
        DISPLAY_SOURCES.register("item_vacuum", ItemVacuumDisplaySource::new);

    private Workshop() {}

    /** Called from the mod constructor: loading the holders adds their fluids, blocks, items, block entities and recipe types. */
    public static void init() {
        WorkshopFluids.init();
        OilPresses.init();
        Sifters.init();
        Gravels.init();
        GravelSupply.init();
        MeshUpkeep.init();
        Screening.init();
        SoilLife.init();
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
        Sifters.register(modEventBus);
        MeshCoatings.register(modEventBus);
        Drying.register(modEventBus);
        HoneyExtractors.register(modEventBus);
        TripHammers.register(modEventBus);
        CokeOvens.register(modEventBus);
        DISPLAY_SOURCES.register(modEventBus);
        HammerTiers.register(modEventBus);
    }

    /** Common setup, inside {@code enqueueWork}: stress values, burner fuels, Display Sources. */
    public static void commonSetup() {
        // Plant Oil: 100 mB keep a Blaze Burner Kindled for 400 ticks.
        BurnerFluidFuel.register(WorkshopFluids.PLANT_OIL.source(), 100, 400);
        OilPresses.commonSetup();
        Sifters.commonSetup();
        MeshUpkeep.commonSetup();
        Screening.commonSetup();
        GravelSupply.commonSetup();
        Looms.commonSetup();
        Bellows.commonSetup();
        HoneyExtractors.commonSetup();
        ItemVacuums.commonSetup();
        TripHammers.commonSetup();
        ComposterDrums.commonSetup();
        Fishers.commonSetup();
        CokeOvens.commonSetup();

        for (Machine<?, ?> machine : List.of(OilPresses.PRESS, OilPresses.COMPRESSED_PRESS, Looms.LOOM, ComposterDrums.DRUM,
            ComposterDrums.COMPRESSED_DRUM, Sifters.SIFTER, Sifters.COMPRESSED_SIFTER, HoneyExtractors.EXTRACTOR,
            MeshUpkeep.LOOM, GravelSupply.BREAKER, Screening.DECK_SIFTER))
            DisplaySource.BY_BLOCK.add(machine.block().get(), MACHINE_DISPLAY_SOURCE.get());
        DisplaySource.BY_BLOCK.add(Fishers.FISHER.block().get(), FISHER_DISPLAY_SOURCE.get());
        DisplaySource.BY_BLOCK.add(Fishers.COMPRESSED_FISHER.block().get(), FISHER_DISPLAY_SOURCE.get());
        DisplaySource.BY_BLOCK.add(ItemVacuums.ANDESITE.block().get(), VACUUM_DISPLAY_SOURCE.get());
        DisplaySource.BY_BLOCK.add(ItemVacuums.BRASS.block().get(), VACUUM_DISPLAY_SOURCE.get());
        HammerTiers.commonSetup();
        MachineKit.commonSetup();
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        BurnerFluidFuel.registerCapabilities(event);
        OilPresses.registerCapabilities(event);
        Sifters.registerCapabilities(event);
        MeshUpkeep.registerCapabilities(event);
        Screening.registerCapabilities(event);
        GravelSupply.registerCapabilities(event);
        Looms.registerCapabilities(event);
        Bellows.registerCapabilities(event);
        HoneyExtractors.registerCapabilities(event);
        ItemVacuums.registerCapabilities(event);
        TripHammers.registerCapabilities(event);
        ComposterDrums.registerCapabilities(event);
        Fishers.registerCapabilities(event);
        CokeOvens.registerCapabilities(event);
        HammerTiers.registerCapabilities(event);
        MachineKit.registerCapabilities(event);
    }

    /** Creative tab entries (Create's base tab), in order. */
    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        items.addAll(OilPresses.tabItems());
        items.addAll(Sifters.tabItems());
        items.addAll(Gravels.tabItems());
        items.addAll(MeshUpkeep.tabItems());
        items.addAll(Screening.tabItems());
        items.addAll(SoilLife.tabItems());
        items.addAll(GravelSupply.tabItems());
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
