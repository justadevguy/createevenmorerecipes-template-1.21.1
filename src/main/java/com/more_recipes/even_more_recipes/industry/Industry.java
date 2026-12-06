package com.more_recipes.even_more_recipes.industry;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.industry.crucible.Crucibles;
import com.more_recipes.even_more_recipes.industry.exchanger.HeatExchangers;
import com.more_recipes.even_more_recipes.industry.flare.FlareStacks;
import com.more_recipes.even_more_recipes.freezing.Freezing;
import com.more_recipes.even_more_recipes.industry.asphalt.Asphalts;
import com.more_recipes.even_more_recipes.industry.chiller.Chillers;

import com.more_recipes.even_more_recipes.industry.crucible.CrucibleDisplaySource;
import com.more_recipes.even_more_recipes.industry.distillation.DistillationDisplaySource;
import com.more_recipes.even_more_recipes.industry.exchanger.HeatExchangerDisplaySource;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.registry.CreateRegistries;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * The Industry update: mid (Steel) and late (Blazesteel) machines, built in stages. This holder owns the shared
 * parts (Hardened Steel and the Blazesteel Rod), the fluids ({@link IndustryFluids}) and the hook points; every
 * machine will get its own sub-package with a sub-holder, hooked in with ONE line in each method below (and one in
 * {@code client/IndustryClient}), as in the Workshop. The parts have no recipes yet: later machines make them.
 */
public final class Industry {

    /** Tempered sheet: made by quenching Steel Sheets in coolant (later stage). Tag {@code c:plates/hardened_steel}. */
    public static final DeferredItem<Item> HARDENED_STEEL_SHEET =
        CreateEvenMoreRecipes.ITEMS.registerSimpleItem("hardened_steel_sheet");
    /** Tag {@code c:gears/hardened_steel}. */
    public static final DeferredItem<Item> HARDENED_STEEL_GEAR =
        CreateEvenMoreRecipes.ITEMS.registerSimpleItem("hardened_steel_gear");
    /** Fire resistant, like the other Blazesteel items. Tag {@code c:rods/blazesteel}. */
    public static final DeferredItem<Item> BLAZESTEEL_ROD =
        CreateEvenMoreRecipes.ITEMS.registerSimpleItem("blazesteel_rod", new Item.Properties().fireResistant());

    /** The Industry's Display Sources (lang {@code createevenmorerecipes.display_source.<id>.*}); bound in {@link #commonSetup}. */
    public static final DeferredRegister<DisplaySource> DISPLAY_SOURCES =
        DeferredRegister.create(CreateRegistries.DISPLAY_SOURCE, CreateEvenMoreRecipes.MODID);
    /** Both Steel Crucibles: status, heat, input and output tanks. */
    public static final DeferredHolder<DisplaySource, CrucibleDisplaySource> CRUCIBLE_DISPLAY_SOURCE =
        DISPLAY_SOURCES.register("steel_crucible", CrucibleDisplaySource::new);
    /** The Distillation Column's base: status, heat, tower height and every level's tank. */
    public static final DeferredHolder<DisplaySource, DistillationDisplaySource> DISTILLATION_DISPLAY_SOURCE =
        DISPLAY_SOURCES.register("distillation_column", DistillationDisplaySource::new);
    /** The Heat Exchanger: status, the heat it gives and its fuel. */
    public static final DeferredHolder<DisplaySource, HeatExchangerDisplaySource> EXCHANGER_DISPLAY_SOURCE =
        DISPLAY_SOURCES.register("heat_exchanger", HeatExchangerDisplaySource::new);
    // The Cryo Chiller, Salvagers, Extractor, Forge and Fabricator use the Workshop's machine Display Source.

    private Industry() {}

    /** Called from the mod constructor: loading the holders adds their fluids, blocks, items and block entities. */
    public static void init() {
        IndustryFluids.init();
        // Stage 1: Steel Crucible, Heat Exchanger, Flare Stack
        Crucibles.init();
        HeatExchangers.init();
        FlareStacks.init();

        // Stage 2: Distillation Column, fuels, boiler and engine boosts
        com.more_recipes.even_more_recipes.industry.distillation.Distillation.init();
        com.more_recipes.even_more_recipes.industry.distillation.compressed.CompressedDistillation.init();
        com.more_recipes.even_more_recipes.industry.distillation.condenser.Condensers.init();
        com.more_recipes.even_more_recipes.industry.distillation.valve.DrawOffValves.init();

        // Stage 3: Cryo Chiller, Bulk Freezing, Asphalt
        Chillers.init();
        Asphalts.init();
        com.more_recipes.even_more_recipes.industry.paraffin.Paraffin.init();
        com.more_recipes.even_more_recipes.industry.decor.SteelDecor.init();

        // Stage 4: Salvager, Enchantment Extractor
        com.more_recipes.even_more_recipes.industry.salvager.Salvagers.init();
        com.more_recipes.even_more_recipes.industry.extractor.Extractors.init();

        // Stage 5: Pressure Forge, Mechanism Fabricator
        com.more_recipes.even_more_recipes.industry.forge.PressureForges.init();
        com.more_recipes.even_more_recipes.industry.fabricator.Fabricators.init();
    }

    /** Called from the mod constructor: our own registers (recipe types and serializers, Display Sources, ...). */
    public static void register(IEventBus modEventBus) {
        DISPLAY_SOURCES.register(modEventBus);
        // Stage 1: Steel Crucible, Heat Exchanger, Flare Stack
        Crucibles.register(modEventBus);

        // Stage 2: Distillation Column, fuels, boiler and engine boosts
        com.more_recipes.even_more_recipes.industry.distillation.Distillation.register(modEventBus);

        // Stage 3: Cryo Chiller, Bulk Freezing, Asphalt
        Freezing.register(modEventBus);

        // Stage 4: Salvager, Enchantment Extractor

        // Stage 5: Pressure Forge, Mechanism Fabricator
    }

    /** Common setup, inside {@code enqueueWork}: stress values, fuels, Display Sources, arm points. */
    public static void commonSetup() {
        // Stage 1: Steel Crucible, Heat Exchanger, Flare Stack
        HeatExchangers.commonSetup();
        DisplaySource.BY_BLOCK.add(Crucibles.CRUCIBLE.get(), CRUCIBLE_DISPLAY_SOURCE.get());
        DisplaySource.BY_BLOCK.add(Crucibles.COMPRESSED_CRUCIBLE.get(), CRUCIBLE_DISPLAY_SOURCE.get());
        DisplaySource.BY_BLOCK.add(HeatExchangers.HEAT_EXCHANGER.get(), EXCHANGER_DISPLAY_SOURCE.get());

        // Stage 2: Distillation Column, fuels, boiler and engine boosts
        com.more_recipes.even_more_recipes.industry.fuels.IndustryFuels.commonSetup();
        DisplaySource.BY_BLOCK.add(
            com.more_recipes.even_more_recipes.industry.distillation.Distillation.COLUMN.get(), DISTILLATION_DISPLAY_SOURCE.get());
        DisplaySource.BY_BLOCK.add(com.more_recipes.even_more_recipes.industry.distillation.compressed.CompressedDistillation.COLUMN.get(), DISTILLATION_DISPLAY_SOURCE.get());

        // Stage 3: Cryo Chiller, Bulk Freezing, Asphalt
        Chillers.commonSetup();

        // Stage 4: Salvager, Enchantment Extractor
        com.more_recipes.even_more_recipes.industry.salvager.Salvagers.commonSetup();
        com.more_recipes.even_more_recipes.industry.extractor.Extractors.commonSetup();

        // Stage 5: Pressure Forge, Mechanism Fabricator
        com.more_recipes.even_more_recipes.industry.forge.PressureForges.commonSetup();
        com.more_recipes.even_more_recipes.industry.fabricator.Fabricators.commonSetup();
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        // Stage 1: Steel Crucible, Heat Exchanger, Flare Stack
        Crucibles.registerCapabilities(event);
        HeatExchangers.registerCapabilities(event);
        FlareStacks.registerCapabilities(event);

        // Stage 2: Distillation Column, fuels, boiler and engine boosts
        com.more_recipes.even_more_recipes.industry.distillation.Distillation.registerCapabilities(event);
        com.more_recipes.even_more_recipes.industry.distillation.compressed.CompressedDistillation.registerCapabilities(event);
        com.more_recipes.even_more_recipes.industry.distillation.condenser.Condensers.registerCapabilities(event);
        com.more_recipes.even_more_recipes.industry.distillation.valve.DrawOffValves.registerCapabilities(event);

        // Stage 3: Cryo Chiller, Bulk Freezing, Asphalt
        Chillers.registerCapabilities(event);

        // Stage 4: Salvager, Enchantment Extractor
        com.more_recipes.even_more_recipes.industry.salvager.Salvagers.registerCapabilities(event);
        com.more_recipes.even_more_recipes.industry.extractor.Extractors.registerCapabilities(event);

        // Stage 5: Pressure Forge, Mechanism Fabricator
        com.more_recipes.even_more_recipes.industry.forge.PressureForges.registerCapabilities(event);
        com.more_recipes.even_more_recipes.industry.fabricator.Fabricators.registerCapabilities(event);
    }

    /** Creative tab entries (Create's base tab), in order. */
    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        items.add(HARDENED_STEEL_SHEET.toStack());
        items.add(HARDENED_STEEL_GEAR.toStack());
        items.add(BLAZESTEEL_ROD.toStack());
        // Stage 1: Steel Crucible, Heat Exchanger, Flare Stack
        items.addAll(Crucibles.tabItems());
        items.addAll(HeatExchangers.tabItems());
        items.addAll(FlareStacks.tabItems());

        // Stage 2: Distillation Column, fuels, boiler and engine boosts
        items.addAll(com.more_recipes.even_more_recipes.industry.distillation.Distillation.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.industry.distillation.compressed.CompressedDistillation.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.industry.distillation.condenser.Condensers.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.industry.distillation.valve.DrawOffValves.tabItems());

        // Stage 3: Cryo Chiller, Bulk Freezing, Asphalt
        items.addAll(Chillers.tabItems());
        items.addAll(Asphalts.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.industry.paraffin.Paraffin.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.industry.decor.SteelDecor.tabItems());

        // Stage 4: Salvager, Enchantment Extractor
        items.addAll(com.more_recipes.even_more_recipes.industry.salvager.Salvagers.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.industry.extractor.Extractors.tabItems());

        // Stage 5: Pressure Forge, Mechanism Fabricator
        items.addAll(com.more_recipes.even_more_recipes.industry.forge.PressureForges.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.industry.fabricator.Fabricators.tabItems());
        return items;
    }
}
