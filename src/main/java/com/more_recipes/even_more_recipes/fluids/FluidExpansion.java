package com.more_recipes.even_more_recipes.fluids;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.fluids.capability.wrappers.FluidBucketWrapper;

/**
 * Fluid Expansion update holder (F0a): 61 fluids, 45 buckets and 8 placeable blocks, all registered on the existing
 * registers. See {@code guide/systems/fluid-expansion.md}.
 */
public final class FluidExpansion {

    private FluidExpansion() {}

    /** Mod constructor: loading the holder registers the fluids, buckets and blocks. */
    public static void init() {
        ExpansionFluids.init();
        ExpansionItems.init();
        ExpansionFood.init();
        com.more_recipes.even_more_recipes.fluids.decor.SlagDecor.init();
        com.more_recipes.even_more_recipes.fluids.mechanics.FluidMechanics.init();
        com.more_recipes.even_more_recipes.fluids.mechanics.heater.PipeHeaters.init();
        com.more_recipes.even_more_recipes.fluids.cold.ColdPlates.init();
        com.more_recipes.even_more_recipes.fluids.crude.CrudeWorks.init();
        com.more_recipes.even_more_recipes.fluids.drilling.DrillingWorks.init();
        com.more_recipes.even_more_recipes.fluids.recovery.RecoveryWorks.init();
        com.more_recipes.even_more_recipes.fluids.heavy.HeavyCrudeWorks.init();
        com.more_recipes.even_more_recipes.fluids.tar.TarWorks.init();
        com.more_recipes.even_more_recipes.fluids.lube.LubeWorks.init();
        com.more_recipes.even_more_recipes.fluids.rubber.RubberWorks.init();
        com.more_recipes.even_more_recipes.fluids.plastics.PlasticWorks.init();
        com.more_recipes.even_more_recipes.fluids.loading.FluidLoadingArms.init();
        com.more_recipes.even_more_recipes.fluids.railtank.RailTanks.init();
        com.more_recipes.even_more_recipes.fluids.pyrolysis.Pyrolysis.init();
        com.more_recipes.even_more_recipes.fluids.sulfur.SulfurBurners.init();
        com.more_recipes.even_more_recipes.fluids.scrubber.Scrubbers.init();
        com.more_recipes.even_more_recipes.fluids.reactor.Reactors.init();
        com.more_recipes.even_more_recipes.fluids.electrolyzer.Electrolyzers.init();
        com.more_recipes.even_more_recipes.fluids.reactor.ReactorTiers.init();
        com.more_recipes.even_more_recipes.fluids.electrolyzer.ElectrolyzerTiers.init();
        com.more_recipes.even_more_recipes.fluids.hose.Hoses.init();
        com.more_recipes.even_more_recipes.fluids.bottler.Bottlers.init();
        com.more_recipes.even_more_recipes.fluids.leacher.Leachers.init();
        com.more_recipes.even_more_recipes.fluids.coil.CondensingCoils.init();
        com.more_recipes.even_more_recipes.fluids.tap.TreeTaps.init();
        com.more_recipes.even_more_recipes.fluids.fermentation.FermentationVats.init();
        com.more_recipes.even_more_recipes.fluids.evaporation.EvaporationPans.init();
        com.more_recipes.even_more_recipes.fluids.intake.SeawaterIntakes.init();
        com.more_recipes.even_more_recipes.fluids.steelb.SteelB.init();
        com.more_recipes.even_more_recipes.gasworks.Gasworks.init();
        com.more_recipes.even_more_recipes.fluids.settling.Settling.init(); // F3b
        com.more_recipes.even_more_recipes.fluids.blender.Blender.init();
        com.more_recipes.even_more_recipes.fluids.dip.Dips.init();
        com.more_recipes.even_more_recipes.fluids.vulcanizer.Vulcanizers.init();
        com.more_recipes.even_more_recipes.fluids.decor.PlasticSaltDecor.init();
        com.more_recipes.even_more_recipes.fluids.decor.ConcreteDecor.init();
        com.more_recipes.even_more_recipes.fluids.pvc.PvcTier.init();
        com.more_recipes.even_more_recipes.fluids.decor.FluidDecorA.init();
        com.more_recipes.even_more_recipes.fluids.oxyburner.OxyBurners.init();
        com.more_recipes.even_more_recipes.fluids.horton.HortonSpheres.init();
        com.more_recipes.even_more_recipes.fluids.argonlamp.ArgonLamps.init();
        com.more_recipes.even_more_recipes.fluids.airintake.AirIntakes.init();
        com.more_recipes.even_more_recipes.fluids.compressor.GasCompressors.init();
        com.more_recipes.even_more_recipes.fluids.cylinder.GasCylinders.init();
        com.more_recipes.even_more_recipes.fluids.tier.RowTiers.init();
        com.more_recipes.even_more_recipes.fluids.reformer.Reformers.init();
        com.more_recipes.even_more_recipes.fluids.turbine.GasTurbines.init();
        com.more_recipes.even_more_recipes.fluids.oxygen_injector.OxygenInjectors.init();
        com.more_recipes.even_more_recipes.fluids.sprayer.LiquidSprayers.init();
        com.more_recipes.even_more_recipes.fluids.etcher.AcidEtchers.init();
        com.more_recipes.even_more_recipes.fluids.cryo_quench.CryoQuenches.init();
        com.more_recipes.even_more_recipes.fluids.extractor.SolventExtractors.init();
        com.more_recipes.even_more_recipes.fluids.etcher.AcidEtcherTiers.init();
        com.more_recipes.even_more_recipes.fluids.extractor.SolventExtractorTiers.init();
        com.more_recipes.even_more_recipes.fluids.utility.FluidUtilities.init();
        com.more_recipes.even_more_recipes.oilworks.OilWorks.init();
        com.more_recipes.even_more_recipes.fluids2.FluidExpansion2.init();
        com.more_recipes.even_more_recipes.fluids3.FluidExpansion3.init();
        com.more_recipes.even_more_recipes.fluids4.FluidExpansion4.init();
    }

    /** Mod constructor: our own registers (fluids ride on OreProcessing's registers, already bound). */
    public static void register(IEventBus modEventBus) {
        FluidExpansionAdvancements.register(modEventBus); // F12
        FluidUsesDisplaySources.register(modEventBus);
        CastIronB.init(); // F4b
        CastIronB.register(modEventBus); // F4b
        com.more_recipes.even_more_recipes.fluids.cold.ColdPlates.register(modEventBus);
        com.more_recipes.even_more_recipes.fluids.crude.CrudeWorks.register(modEventBus);
        com.more_recipes.even_more_recipes.fluids.drilling.DrillingWorks.register(modEventBus);
        com.more_recipes.even_more_recipes.fluids.recovery.RecoveryWorks.register(modEventBus);
        com.more_recipes.even_more_recipes.fluids.railtank.RailTanks.register(modEventBus);
        com.more_recipes.even_more_recipes.fluids.pyrolysis.Pyrolysis.register(modEventBus);
        com.more_recipes.even_more_recipes.fluids.reactor.Reactors.register(modEventBus);
        com.more_recipes.even_more_recipes.fluids.horton.HortonSpheres.register(modEventBus);
        com.more_recipes.even_more_recipes.oilworks.OilWorks.register(modEventBus);
        com.more_recipes.even_more_recipes.fluids2.FluidExpansion2.register(modEventBus);
        com.more_recipes.even_more_recipes.fluids3.FluidExpansion3.register(modEventBus);
    }

    /** Common setup, inside {@code enqueueWork}. */
    public static void commonSetup() {
        ExpansionLiquidBlock.registerInteractions();
        CastIronB.commonSetup(); // F4b
        com.more_recipes.even_more_recipes.fluids.mechanics.FluidMechanics.commonSetup();
        com.more_recipes.even_more_recipes.fluids.cold.ColdPlates.commonSetup();
        com.more_recipes.even_more_recipes.fluids.crude.CrudeWorks.commonSetup();
        com.more_recipes.even_more_recipes.fluids.drilling.DrillingWorks.commonSetup();
        com.more_recipes.even_more_recipes.fluids.recovery.RecoveryWorks.commonSetup();
        com.more_recipes.even_more_recipes.fluids.heavy.HeavyCrudeWorks.commonSetup();
        com.more_recipes.even_more_recipes.fluids.tar.TarWorks.commonSetup();
        com.more_recipes.even_more_recipes.fluids.lube.LubeWorks.commonSetup();
        com.more_recipes.even_more_recipes.fluids.rubber.RubberWorks.commonSetup();
        com.more_recipes.even_more_recipes.fluids.plastics.PlasticWorks.commonSetup();
        com.more_recipes.even_more_recipes.fluids.railtank.RailTanks.commonSetup();
        com.more_recipes.even_more_recipes.fluids.pyrolysis.Pyrolysis.commonSetup();
        com.more_recipes.even_more_recipes.fluids.sulfur.SulfurBurners.commonSetup();
        com.more_recipes.even_more_recipes.fluids.reactor.Reactors.commonSetup();
        com.more_recipes.even_more_recipes.fluids.electrolyzer.Electrolyzers.commonSetup();
        com.more_recipes.even_more_recipes.fluids.reactor.ReactorTiers.commonSetup();
        com.more_recipes.even_more_recipes.fluids.electrolyzer.ElectrolyzerTiers.commonSetup();
        com.more_recipes.even_more_recipes.fluids.hose.Hoses.commonSetup();
        com.more_recipes.even_more_recipes.fluids.bottler.Bottlers.commonSetup();
        com.more_recipes.even_more_recipes.fluids.leacher.Leachers.commonSetup();
        com.more_recipes.even_more_recipes.fluids.coil.CondensingCoils.commonSetup();
        com.more_recipes.even_more_recipes.fluids.intake.SeawaterIntakes.commonSetup();
        com.more_recipes.even_more_recipes.fluids.steelb.SteelB.commonSetup();
        com.more_recipes.even_more_recipes.gasworks.Gasworks.commonSetup();
        com.more_recipes.even_more_recipes.fluids.fuels.ExpansionFuels.commonSetup();
        com.more_recipes.even_more_recipes.fluids.horton.HortonSpheres.commonSetup();
        com.more_recipes.even_more_recipes.fluids.airintake.AirIntakes.commonSetup();
        com.more_recipes.even_more_recipes.fluids.compressor.GasCompressors.commonSetup();
        com.more_recipes.even_more_recipes.fluids.reformer.Reformers.commonSetup();
        com.more_recipes.even_more_recipes.fluids.turbine.GasTurbines.commonSetup();
        com.more_recipes.even_more_recipes.fluids.sprayer.LiquidSprayers.commonSetup();
        com.more_recipes.even_more_recipes.fluids.cryo_quench.CryoQuenches.commonSetup();
        com.more_recipes.even_more_recipes.fluids.extractor.SolventExtractors.commonSetup();
        com.more_recipes.even_more_recipes.fluids.extractor.SolventExtractorTiers.commonSetup();
        FluidUsesDisplaySources.commonSetup();
        com.more_recipes.even_more_recipes.oilworks.OilWorks.commonSetup();
        com.more_recipes.even_more_recipes.fluids2.FluidExpansion2.commonSetup();
        com.more_recipes.even_more_recipes.fluids3.FluidExpansion3.commonSetup();
        com.more_recipes.even_more_recipes.fluids4.FluidExpansion4.commonSetup();
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        CastIronB.registerCapabilities(event); // F4b
        // NeoForge's CapabilityHooks registers FluidBucketWrapper only for items whose class is exactly BucketItem,
        // so the placeable buckets already have the capability; the SealedBucketItem subclass needs it from us.
        for (ExpansionFluid fluid : ExpansionFluids.all()) {
            if (fluid.bucket() != null && !fluid.placeable())
                event.registerItem(Capabilities.FluidHandler.ITEM, (stack, ctx) -> new FluidBucketWrapper(stack),
                    fluid.bucket().get());
        }
        com.more_recipes.even_more_recipes.fluids.reactor.Reactors.registerCapabilities(event);
        com.more_recipes.even_more_recipes.fluids.electrolyzer.Electrolyzers.registerCapabilities(event);
        com.more_recipes.even_more_recipes.fluids.reactor.ReactorTiers.registerCapabilities(event);
        com.more_recipes.even_more_recipes.fluids.electrolyzer.ElectrolyzerTiers.registerCapabilities(event);
        com.more_recipes.even_more_recipes.fluids.pyrolysis.Pyrolysis.registerCapabilities(event);
        com.more_recipes.even_more_recipes.fluids.sulfur.SulfurBurners.registerCapabilities(event);
        com.more_recipes.even_more_recipes.fluids.scrubber.Scrubbers.registerCapabilities(event);
        com.more_recipes.even_more_recipes.fluids.mechanics.heater.PipeHeaters.registerCapabilities(event);
        com.more_recipes.even_more_recipes.fluids.cold.ColdPlates.registerCapabilities(event);
        com.more_recipes.even_more_recipes.fluids.crude.CrudeWorks.registerCapabilities(event);
        com.more_recipes.even_more_recipes.fluids.drilling.DrillingWorks.registerCapabilities(event);
        com.more_recipes.even_more_recipes.fluids.recovery.RecoveryWorks.registerCapabilities(event);
        com.more_recipes.even_more_recipes.fluids.heavy.HeavyCrudeWorks.registerCapabilities(event);
        com.more_recipes.even_more_recipes.fluids.tar.TarWorks.registerCapabilities(event);
        com.more_recipes.even_more_recipes.fluids.lube.LubeWorks.registerCapabilities(event);
        com.more_recipes.even_more_recipes.fluids.rubber.RubberWorks.registerCapabilities(event);
        com.more_recipes.even_more_recipes.fluids.plastics.PlasticWorks.registerCapabilities(event);
        com.more_recipes.even_more_recipes.fluids.loading.FluidLoadingArms.registerCapabilities(event);
        com.more_recipes.even_more_recipes.fluids.railtank.RailTanks.registerCapabilities(event);
        com.more_recipes.even_more_recipes.fluids.hose.Hoses.registerCapabilities(event);
        com.more_recipes.even_more_recipes.fluids.bottler.Bottlers.registerCapabilities(event);
        com.more_recipes.even_more_recipes.fluids.leacher.Leachers.registerCapabilities(event);
        com.more_recipes.even_more_recipes.fluids.coil.CondensingCoils.registerCapabilities(event);
        com.more_recipes.even_more_recipes.fluids.tap.TreeTaps.registerCapabilities(event);
        com.more_recipes.even_more_recipes.fluids.fermentation.FermentationVats.registerCapabilities(event);
        com.more_recipes.even_more_recipes.fluids.evaporation.EvaporationPans.registerCapabilities(event);
        com.more_recipes.even_more_recipes.fluids.intake.SeawaterIntakes.registerCapabilities(event);
        com.more_recipes.even_more_recipes.fluids.steelb.SteelB.registerCapabilities(event);
        com.more_recipes.even_more_recipes.gasworks.Gasworks.registerCapabilities(event);
        com.more_recipes.even_more_recipes.fluids.settling.Settling.registerCapabilities(event); // F3b
        com.more_recipes.even_more_recipes.fluids.blender.Blender.registerCapabilities(event);
        com.more_recipes.even_more_recipes.fluids.dip.Dips.registerCapabilities(event);
        com.more_recipes.even_more_recipes.fluids.vulcanizer.Vulcanizers.registerCapabilities(event);
        com.more_recipes.even_more_recipes.fluids.oxyburner.OxyBurners.registerCapabilities(event);
        com.more_recipes.even_more_recipes.fluids.horton.HortonSpheres.registerCapabilities(event);
        com.more_recipes.even_more_recipes.fluids.argonlamp.ArgonLamps.registerCapabilities(event);
        com.more_recipes.even_more_recipes.fluids.airintake.AirIntakes.registerCapabilities(event);
        com.more_recipes.even_more_recipes.fluids.compressor.GasCompressors.registerCapabilities(event);
        com.more_recipes.even_more_recipes.fluids.cylinder.GasCylinders.registerCapabilities(event);
        com.more_recipes.even_more_recipes.fluids.tier.RowTiers.registerCapabilities(event);
        com.more_recipes.even_more_recipes.fluids.reformer.Reformers.registerCapabilities(event);
        com.more_recipes.even_more_recipes.fluids.turbine.GasTurbines.registerCapabilities(event);
        com.more_recipes.even_more_recipes.fluids.oxygen_injector.OxygenInjectors.registerCapabilities(event);
        com.more_recipes.even_more_recipes.fluids.sprayer.LiquidSprayers.registerCapabilities(event);
        com.more_recipes.even_more_recipes.fluids.etcher.AcidEtchers.registerCapabilities(event);
        com.more_recipes.even_more_recipes.fluids.cryo_quench.CryoQuenches.registerCapabilities(event);
        com.more_recipes.even_more_recipes.fluids.extractor.SolventExtractors.registerCapabilities(event);
        com.more_recipes.even_more_recipes.fluids.etcher.AcidEtcherTiers.registerCapabilities(event);
        com.more_recipes.even_more_recipes.fluids.extractor.SolventExtractorTiers.registerCapabilities(event);
        com.more_recipes.even_more_recipes.fluids.utility.FluidUtilities.registerCapabilities(event);
        com.more_recipes.even_more_recipes.oilworks.OilWorks.registerCapabilities(event);
        com.more_recipes.even_more_recipes.fluids2.FluidExpansion2.registerCapabilities(event);
        com.more_recipes.even_more_recipes.fluids3.FluidExpansion3.registerCapabilities(event);
        com.more_recipes.even_more_recipes.fluids4.FluidExpansion4.registerCapabilities(event);
    }

    /** The buckets, for the creative tab. */
    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        items.addAll(CastIronB.tabItems()); // F4b
        items.addAll(ExpansionItems.tabItems());
        items.addAll(ExpansionFood.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.fluids.decor.SlagDecor.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.fluids.mechanics.FluidMechanics.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.fluids.mechanics.heater.PipeHeaters.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.fluids.cold.ColdPlates.tabItems());
        com.more_recipes.even_more_recipes.fluids.loading.FluidLoadingArms.tabItems(items);
        com.more_recipes.even_more_recipes.fluids.railtank.RailTanks.tabItems(items);
        items.addAll(com.more_recipes.even_more_recipes.fluids.crude.CrudeWorks.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.fluids.drilling.DrillingWorks.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.fluids.recovery.RecoveryWorks.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.fluids.heavy.HeavyCrudeWorks.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.fluids.tar.TarWorks.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.fluids.lube.LubeWorks.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.fluids.rubber.RubberWorks.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.fluids.plastics.PlasticWorks.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.fluids.pyrolysis.Pyrolysis.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.fluids.sulfur.SulfurBurners.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.fluids.scrubber.Scrubbers.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.fluids.reactor.Reactors.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.fluids.electrolyzer.Electrolyzers.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.fluids.reactor.ReactorTiers.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.fluids.electrolyzer.ElectrolyzerTiers.tabItems());
        for (ExpansionFluid fluid : ExpansionFluids.all()) {
            if (fluid.bucket() != null) items.add(fluid.bucket().toStack());
        }
        items.addAll(com.more_recipes.even_more_recipes.fluids.hose.Hoses.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.fluids.bottler.Bottlers.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.fluids.leacher.Leachers.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.fluids.coil.CondensingCoils.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.fluids.tap.TreeTaps.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.fluids.fermentation.FermentationVats.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.fluids.evaporation.EvaporationPans.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.fluids.intake.SeawaterIntakes.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.fluids.steelb.SteelB.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.gasworks.Gasworks.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.fluids.settling.Settling.tabItems()); // F3b
        items.addAll(com.more_recipes.even_more_recipes.fluids.blender.Blender.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.fluids.dip.Dips.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.fluids.vulcanizer.Vulcanizers.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.fluids.decor.PlasticSaltDecor.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.fluids.decor.ConcreteDecor.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.fluids.pvc.PvcTier.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.fluids.decor.FluidDecorA.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.fluids.oxyburner.OxyBurners.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.fluids.horton.HortonSpheres.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.fluids.argonlamp.ArgonLamps.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.fluids.airintake.AirIntakes.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.fluids.compressor.GasCompressors.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.fluids.cylinder.GasCylinders.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.fluids.tier.RowTiers.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.fluids.reformer.Reformers.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.fluids.turbine.GasTurbines.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.fluids.oxygen_injector.OxygenInjectors.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.fluids.sprayer.LiquidSprayers.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.fluids.etcher.AcidEtchers.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.fluids.cryo_quench.CryoQuenches.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.fluids.extractor.SolventExtractors.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.fluids.etcher.AcidEtcherTiers.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.fluids.extractor.SolventExtractorTiers.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.fluids.utility.FluidUtilities.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.oilworks.OilWorks.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.fluids2.FluidExpansion2.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.fluids3.FluidExpansion3.tabItems());
        items.addAll(com.more_recipes.even_more_recipes.fluids4.FluidExpansion4.tabItems());
        return items;
    }
}
