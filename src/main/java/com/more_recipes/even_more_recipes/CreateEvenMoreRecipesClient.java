package com.more_recipes.even_more_recipes;

import com.more_recipes.even_more_recipes.nozzle.client.NozzlesClient;
import com.more_recipes.even_more_recipes.fabrication.client.FabricationClient;
import com.more_recipes.even_more_recipes.hardware.client.HardwareClient;
import com.more_recipes.even_more_recipes.lubrication.client.LubricationClient;
import com.more_recipes.even_more_recipes.industry.client.IndustryClient;
import com.more_recipes.even_more_recipes.workshop.client.WorkshopClient;
import com.more_recipes.even_more_recipes.thermal.Thermal;
import com.more_recipes.even_more_recipes.util.BottomShaftRenderer;
import com.more_recipes.even_more_recipes.network.client.NetworkClient;
import com.more_recipes.even_more_recipes.kinetic.client.KineticClient;
import com.more_recipes.even_more_recipes.blazesteel.client.BlazesteelClient;
import com.more_recipes.even_more_recipes.compressed_kinetics.client.CompressedKineticPartials;
import com.more_recipes.even_more_recipes.compressed_kinetics.client.CompressedMillstoneRenderer;
import com.more_recipes.even_more_recipes.compressed_kinetics.client.CompressedMixerRenderer;
import com.more_recipes.even_more_recipes.compressed_kinetics.client.CompressedMixerVisual;
import com.more_recipes.even_more_recipes.compressed_kinetics.client.CompressedWaterWheelRenderer;
import com.more_recipes.even_more_recipes.compressed_kinetics.client.CompressedWaterWheelVisual;
import com.simibubi.create.content.contraptions.bearing.BearingRenderer;
import com.simibubi.create.content.contraptions.bearing.BearingVisual;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.content.kinetics.deployer.DeployerRenderer;
import com.simibubi.create.content.kinetics.deployer.DeployerVisual;
import com.more_recipes.even_more_recipes.compressed_kinetics.client.CompressedPressRenderer;
import com.more_recipes.even_more_recipes.compressed_kinetics.client.CompressedPressVisual;
import com.more_recipes.even_more_recipes.advanced_gauge.client.GaugeTierPartials;
import com.more_recipes.even_more_recipes.compressed_frogport.client.CompressedFrogportPartials;
import com.simibubi.create.content.logistics.packagePort.frogport.FrogportRenderer;
import com.simibubi.create.content.logistics.packager.PackagerRenderer;
import com.simibubi.create.content.logistics.packager.PackagerVisual;
import com.simibubi.create.content.logistics.packagePort.frogport.FrogportVisual;
import com.more_recipes.even_more_recipes.compressed_packager.client.PackagerDriveRenderer;
import com.more_recipes.even_more_recipes.compressed_spout.client.CompressedSpoutPartials;
import com.more_recipes.even_more_recipes.extreme_burner.client.UltraBurnerPartials;
import com.more_recipes.even_more_recipes.util.BackShaftRenderer;
import com.more_recipes.even_more_recipes.tiered_fluids.client.TieredFluidsClient;
import com.more_recipes.even_more_recipes.parallel.client.ParallelClient;
import com.more_recipes.even_more_recipes.advanced_logistics.client.AdvancedLogisticsClient;
import com.more_recipes.even_more_recipes.ore_processing.client.OreProcessingClient;
import com.more_recipes.even_more_recipes.ore_processing.centrifuge.client.CentrifugeClient;
import com.more_recipes.even_more_recipes.ore_processing.autoclave.client.AutoclaveClient;
import com.more_recipes.even_more_recipes.ore_processing.flotation.client.FlotationClient;
import com.more_recipes.even_more_recipes.logistics_node.client.LogisticsNodeClient;
import com.simibubi.create.CreateClient;
import com.simibubi.create.content.decoration.encasing.EncasedCTBehaviour;
import com.simibubi.create.content.fluids.drain.ItemDrainRenderer;
import com.simibubi.create.content.fluids.spout.SpoutRenderer;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;
import com.simibubi.create.content.processing.burner.BlazeBurnerRenderer;
import com.simibubi.create.content.processing.burner.BlazeBurnerVisual;
import com.simibubi.create.foundation.block.connected.CTModel;
import com.simibubi.create.foundation.block.connected.CTSpriteShiftEntry;
import com.simibubi.create.foundation.block.connected.SimpleCTBehaviour;

import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

// This class will not load on dedicated servers. Accessing client side code from here is safe.
@Mod(value = CreateEvenMoreRecipes.MODID, dist = Dist.CLIENT)
// You can use EventBusSubscriber to automatically register all static methods in the class annotated with @SubscribeEvent
@EventBusSubscriber(modid = CreateEvenMoreRecipes.MODID, value = Dist.CLIENT)
public class CreateEvenMoreRecipesClient {
    public CreateEvenMoreRecipesClient(ModContainer container, IEventBus modEventBus) {
        // Allows NeoForge to create a config screen for this mod's configs.
        // The config screen is accessed by going to the Mods screen > clicking on your mod > clicking on config.
        // Do not forget to add translations for your config options to the en_us.json file.
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);

        com.more_recipes.even_more_recipes.gametest.WorldShots.init();
        modEventBus.addListener(CreateEvenMoreRecipesClient::registerRenderers);
        modEventBus.addListener(CreateEvenMoreRecipesClient::registerVisuals);
        modEventBus.addListener(NozzlesClient::registerParticles);
        modEventBus.addListener(com.more_recipes.even_more_recipes.tacz.specialammo.SwitchAmmoClient::registerKeys);
        // Ore refining slurries: tinted fluid textures
        OreProcessingClient.register(modEventBus);
        // Blazesteel: Molten Blaze's tinted fluid textures
        BlazesteelClient.register(modEventBus);
        // Kinetic tier: Gear Oil's tinted fluid textures
        KineticClient.register(modEventBus);
        com.more_recipes.even_more_recipes.supply.client.SupplyClient.register(modEventBus);
        // Logistics Node: its screen and its model drawn on chain conveyor links
        LogisticsNodeClient.register(modEventBus);
        com.more_recipes.even_more_recipes.water.client.WaterPower5Client.init(modEventBus); // Fluid Expansion V chat 3
        com.more_recipes.even_more_recipes.culinary.client.PantryClient.init(modEventBus); // Culinary: Pantry Cabinet screen, Display Case renderer
        com.more_recipes.even_more_recipes.culinary.client.ParlourClient.init(modEventBus); // Dessert Expansion: parlour and shop
        com.more_recipes.even_more_recipes.benchkit.client.BenchClient.init(modEventBus); // tools/tables/gen_benches.py
        com.more_recipes.even_more_recipes.culinary.client.CulinaryStationClient.init(); // Culinary III: turning spit and skewers
        com.more_recipes.even_more_recipes.culinary2.dining.client.DiningClient.init(modEventBus); // Culinary II: Well Fed HUD, food groups, journal screen
        com.more_recipes.even_more_recipes.network.dispatch.client.DispatchClient.init(modEventBus); // Q14 Dispatch Core
        com.more_recipes.even_more_recipes.postal.client.PostalClient.init(modEventBus); // Postal: Address Book scroll
        com.more_recipes.even_more_recipes.awayfactory.client.SurveyToolClient.init(); // Away Factory
        com.more_recipes.even_more_recipes.travel.client.TravelClient.init(modEventBus);
        com.more_recipes.even_more_recipes.trolley.client.TrolleyClient.init(modEventBus); // Trolley Expansion: painted trolley band

        // Recoloured partial models have to be known before models load.
        // Iron / Compressed / Compressed Iron fluid blocks: partials, connected textures and model swaps.
        TieredFluidsClient.init();
        com.more_recipes.even_more_recipes.smart_pump.client.SmartPumpsClient.init(); // Smart Mechanical Pumps
        ParallelClient.init();
        UltraBurnerPartials.init();
        CompressedSpoutPartials.init();
        CompressedKineticPartials.init();
        CompressedFrogportPartials.init();
        PackagerDriveRenderer.init();
        GaugeTierPartials.init();
        AdvancedLogisticsClient.init();
        NetworkClient.init();
        com.more_recipes.even_more_recipes.indlog.client.IndLogClient.init(); // Industrial Logistics
        com.more_recipes.even_more_recipes.logistics2.client.Logistics2Client.init();
        com.more_recipes.even_more_recipes.transport.client.RouterPartials.init();
        KineticClient.init();
        CentrifugeClient.init();
        // Workshop update: fluids, partials, renderers and visuals of its machines
        WorkshopClient.init(modEventBus);
        com.more_recipes.even_more_recipes.workshop.client.GeneratorKitClient.init(modEventBus); // every GeneratorKit block
        com.more_recipes.even_more_recipes.workshop.client.MachineKitClient.init(modEventBus); // every MachineKit machine
        com.more_recipes.even_more_recipes.nature.client.FarmKitClient.init(modEventBus); // every FarmKit machine
        com.more_recipes.even_more_recipes.drivekit.client.DriveKitClient.init(modEventBus); // tools/tables/gen_drives.py
        com.more_recipes.even_more_recipes.util.MetalBlocksClient.init(modEventBus); // every MetalBlocks set
        com.more_recipes.even_more_recipes.linkkit.client.LinkKitClient.init(modEventBus); // every LinkKit link
        com.more_recipes.even_more_recipes.areakit.client.AreaKitClient.init(modEventBus); // every AreaKit device with a shaft
        com.more_recipes.even_more_recipes.devicekit.client.DeviceKitClient.init(modEventBus); // every DeviceKit shaft
        com.more_recipes.even_more_recipes.storagekit.client.StorageKitClient.init(modEventBus); // every StorageKit block that shows its items
        // Industry update: fluids (and later its machines' partials, renderers and visuals)
        IndustryClient.init(modEventBus);
        // Fabrication update: partials, renderers and visuals of its machines
        FabricationClient.init(modEventBus);
        // Foundry update: fluids, partials, renderers and visuals of its machines
        com.more_recipes.even_more_recipes.foundry.client.FoundryClient.init(modEventBus);
        // Frontier update: fluids, partials, renderers, visuals and screens of its machines
        com.more_recipes.even_more_recipes.frontier.client.FrontierClient.init(modEventBus);
        // Homestead & Frontier Expansion
        com.more_recipes.even_more_recipes.homestead.client.HomesteadClient.init(modEventBus);
        // Supercompressed tier: partials, renderers and visuals
        com.more_recipes.even_more_recipes.supercompressed.client.SupercompressedClient.init(modEventBus);
        // Drivetrain & Gearing update: partials, renderers, and visuals
        com.more_recipes.even_more_recipes.drivetrain.client.DrivetrainClient.init(modEventBus);
        // Infrastructure update: partials, renderers and visuals of its blocks
        com.more_recipes.even_more_recipes.infrastructure.client.InfrastructureClient.init(modEventBus);
        // Redstone Synthesis update: its fluids
        com.more_recipes.even_more_recipes.redstone.client.RedstoneSynthesisClient.init(modEventBus);
        com.more_recipes.even_more_recipes.fluids.client.FluidExpansionClient.init(modEventBus);
        com.more_recipes.even_more_recipes.gasworks.client.GasworksClient.init(modEventBus);
        com.more_recipes.even_more_recipes.ironworks.client.IronWorksClient.init(modEventBus);
        com.more_recipes.even_more_recipes.ironworks.client.IronWorksBClient.init(modEventBus);
        com.more_recipes.even_more_recipes.ironworks.client.IronWorksCClient.init(modEventBus);
        com.more_recipes.even_more_recipes.steelworks.client.SteelWorksClient.init(modEventBus);
        com.more_recipes.even_more_recipes.industry2.client.Industry2AClient.init(modEventBus);
        com.more_recipes.even_more_recipes.industry2.client.Industry2BClient.init(modEventBus);
        com.more_recipes.even_more_recipes.industry2.client.Industry2CClient.init(modEventBus);
        com.more_recipes.even_more_recipes.titanium.client.TitaniumClient.init(modEventBus);
        com.more_recipes.even_more_recipes.fortified.client.FortifiedClient.init(modEventBus);
        com.more_recipes.even_more_recipes.steelvariants.client.SteelVariantsClient.init(modEventBus);
        com.more_recipes.even_more_recipes.industry4.client.CarbonSteelClient.init(modEventBus);
        com.more_recipes.even_more_recipes.cryosteel.client.CryosteelClient.init(modEventBus);
        com.more_recipes.even_more_recipes.redstone.bath.client.StabilizingBathClient.init(modEventBus);
        com.more_recipes.even_more_recipes.redstone.amalgamator.client.AmalgamatorClient.init(modEventBus);
        com.more_recipes.even_more_recipes.redstone.amalgamator.client.AmalgamatorTiersClient.init(modEventBus);
        com.more_recipes.even_more_recipes.redstone.infuser.client.ChargeInfuserClient.init(modEventBus);
        com.more_recipes.even_more_recipes.redstone.infuser.client.InfuserTiersClient.init(modEventBus);
        // Millworks update: partials, renderers, visuals and screens of its blocks
        com.more_recipes.even_more_recipes.millworks.client.MillworksClient.init(modEventBus);
        com.more_recipes.even_more_recipes.measuring.client.MeasuringClient.init(modEventBus);
        com.more_recipes.even_more_recipes.fluidindustry.client.BronzePlumbingClient.init(modEventBus);
        com.more_recipes.even_more_recipes.fluidindustry.client.BronzeFoundryClient.init(modEventBus);
        com.more_recipes.even_more_recipes.transport.client.TransportClient.init(modEventBus);
        com.more_recipes.even_more_recipes.casing_expansion.client.CasingExpansionClient.init(modEventBus);
        // Hardware update: partials, renderers and visuals of its machines
        HardwareClient.init(modEventBus);
        com.more_recipes.even_more_recipes.utility_alloys.client.UtilityAlloysClient.init(modEventBus);
        // Lubrication update: fluid tints, oilers, cans, Central Lubricator
        LubricationClient.init(modEventBus);
        com.more_recipes.even_more_recipes.maintenance.client.MaintenanceClient.init(modEventBus);
        com.more_recipes.even_more_recipes.revolution.client.RevolutionClient.init(modEventBus);
        com.more_recipes.even_more_recipes.nature.client.NatureClient.init(modEventBus);
        com.more_recipes.even_more_recipes.traps.client.TrapsClient.init(modEventBus);
        // Quartz update: Quartz Solution tint
        com.more_recipes.even_more_recipes.quartz.client.QuartzClient.init(modEventBus);
        com.more_recipes.even_more_recipes.quartz.frost.client.FrostClient.init(modEventBus); // Q6 Frost
        // Quartz Q13: Prism Lamp colour tint
        com.more_recipes.even_more_recipes.quartz.prismatic.client.PrismaticClient.init(modEventBus);
        com.more_recipes.even_more_recipes.quartz.smoky.client.SmokyClient.init(modEventBus);
        com.more_recipes.even_more_recipes.quartz.rose.client.RoseQuartzClient.init(modEventBus);
        com.more_recipes.even_more_recipes.quartz.verdant.client.VerdantClient.init(modEventBus);
        // Quartz Q1: Crystal Growth Chamber renderers and visuals
        com.more_recipes.even_more_recipes.quartz.growth.client.GrowthChamberClient.init(modEventBus);
        com.more_recipes.even_more_recipes.gemworks.client.GemworksClient.init(modEventBus);
        // Q12 Onyx: Null Field Generator shaft
        com.more_recipes.even_more_recipes.quartz.onyx.client.OnyxClient.init(modEventBus);
        com.more_recipes.even_more_recipes.quartz.citrine.tower.client.SolarTowerClient.init(modEventBus); // Q7b Solar Tower
        com.more_recipes.even_more_recipes.quartz.ender.client.EnderClient.init(modEventBus); // Q9 Ender
    }

    // Fallback shaft rendering, used when Flywheel instancing is turned off.
    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        for (var type : com.more_recipes.even_more_recipes.extension.Extensions.allTypes())
            event.registerBlockEntityRenderer(type, BackShaftRenderer::new);
        event.registerBlockEntityRenderer(com.more_recipes.even_more_recipes.tacz.armory.Armory.WEAPON_RACK_BE.get(),
            com.more_recipes.even_more_recipes.tacz.armory.client.WeaponRackRenderer::new);
        event.registerBlockEntityRenderer(CreateEvenMoreRecipes.PACKAGER_DRIVE_BE.get(), PackagerDriveRenderer::new);
        registerRoofRenderer(event);
        event.registerBlockEntityRenderer(CreateEvenMoreRecipes.MECHANICAL_GUNSMITH_BE.get(), BottomShaftRenderer::new);
        event.registerBlockEntityRenderer(CreateEvenMoreRecipes.COMPRESSED_MECHANICAL_GUNSMITH_BE.get(), BottomShaftRenderer::new);
        // Hatch, tray and the package inside (PackagerRendererMixin picks the packager's tray, not the re-packager's).
        event.registerBlockEntityRenderer(CreateEvenMoreRecipes.COMPRESSED_PACKAGER_BE.get(), PackagerRenderer::new);
        // Tanks, engines, glass pipes, pumps, smart pipes and valves of every fluid tier.
        com.more_recipes.even_more_recipes.logext.client.LogExtClient.registerRenderers(event);
        TieredFluidsClient.registerRenderers(event);
        com.more_recipes.even_more_recipes.smart_pump.client.SmartPumpsClient.registerRenderers(event);
        // Parallel machines' moving parts when Flywheel is off.
        ParallelClient.registerRenderers(event);
        AdvancedLogisticsClient.registerRenderers(event);
        NetworkClient.registerRenderers(event);
        com.more_recipes.even_more_recipes.logistics2.client.Logistics2Client.registerRenderers(event);
        com.more_recipes.even_more_recipes.indlog.client.IndLogClient.registerRenderers(event); // Industrial Logistics
        KineticClient.registerRenderers(event);
        com.more_recipes.even_more_recipes.multiblocks.client.GrandMultiblocksClient.registerRenderers(event);
        com.more_recipes.even_more_recipes.quartz.storm.client.QuartzStormClient.registerRenderers(event);
        com.more_recipes.even_more_recipes.tacz.arsenal.TaczArsenalClient.registerRenderers(event);
        event.registerEntityRenderer(com.more_recipes.even_more_recipes.gear.GearKit.THROWN.get(),
            net.minecraft.client.renderer.entity.ThrownItemRenderer::new);
        event.registerEntityRenderer(com.more_recipes.even_more_recipes.tacz.rockets.Rockets.BOMBLET.get(),
            net.minecraft.client.renderer.entity.ThrownItemRenderer::new);
        com.more_recipes.even_more_recipes.traps.client.TrapsClient.registerRenderers(event);
        CentrifugeClient.registerRenderers(event);
        com.more_recipes.even_more_recipes.ruins.client.RuinsClient.registerRenderers(event);
        com.more_recipes.even_more_recipes.arsenal.client.ArsenalClient.registerRenderers(event);
        com.more_recipes.even_more_recipes.mobkit.client.MobKitClient.registerRenderers(event);
        com.more_recipes.even_more_recipes.ownedkit.client.OwnedClient.registerRenderers(event);
        FlotationClient.registerRenderers(event);
        AutoclaveClient.registerRenderers(event);
        // Blaze head, rods and flame when Flywheel is off (BlazeBurnerRendererMixin picks the purple Ultra parts).
        event.registerBlockEntityRenderer(CreateEvenMoreRecipes.EXTREME_BLAZE_BURNER_BE.get(), BlazeBurnerRenderer::new);
        // Spout fluid and nozzle (SpoutRendererMixin picks the compressed nozzle parts), drain fluid and held item.
        event.registerBlockEntityRenderer(CreateEvenMoreRecipes.COMPRESSED_SPOUT_BE.get(), SpoutRenderer::new);
        event.registerBlockEntityRenderer(CreateEvenMoreRecipes.COMPRESSED_ITEM_DRAIN_BE.get(), ItemDrainRenderer::new);
        // Compressed machines' moving parts when Flywheel is off.
        event.registerBlockEntityRenderer(CreateEvenMoreRecipes.COMPRESSED_MILLSTONE_BE.get(), CompressedMillstoneRenderer::new);
        event.registerBlockEntityRenderer(CreateEvenMoreRecipes.COMPRESSED_PRESS_BE.get(), CompressedPressRenderer::new);
        event.registerBlockEntityRenderer(CreateEvenMoreRecipes.COMPRESSED_MIXER_BE.get(), CompressedMixerRenderer::new);
        // Deployer: Create's renderer (its pole and hand keep Create's colours); it also draws the held item.
        event.registerBlockEntityRenderer(CreateEvenMoreRecipes.COMPRESSED_DEPLOYER_BE.get(), DeployerRenderer::new);
        // The whole wheel spins: Create's renderer draws the block's own (recoloured) model.
        event.registerBlockEntityRenderer(CreateEvenMoreRecipes.COMPRESSED_CRUSHING_WHEEL_BE.get(), KineticBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(CreateEvenMoreRecipes.COMPRESSED_WATER_WHEEL_BE.get(), CompressedWaterWheelRenderer::new);
        // Windmill bearing: Create's renderer (its wooden top keeps Create's colours).
        event.registerBlockEntityRenderer(CreateEvenMoreRecipes.COMPRESSED_WINDMILL_BEARING_BE.get(), BearingRenderer::new);
        // Frog, tongue and package (FrogportRendererMixin picks the recoloured parts); also the address nameplate,
        // which it draws even with Flywheel on.
        event.registerBlockEntityRenderer(CreateEvenMoreRecipes.COMPRESSED_FROGPORT_BE.get(), FrogportRenderer::new);
    }

    // Flywheel shaft rendering (the normal path). Without this the shaft is invisible,
    // because Create's renderer stops drawing whenever Flywheel is active.
    private static void registerVisuals(FMLClientSetupEvent event) {
        com.more_recipes.even_more_recipes.transport.client.TransportClient.registerVisuals();
        event.enqueueWork(com.more_recipes.even_more_recipes.transport.client.TransportClient::registerRenderLayers);
        event.enqueueWork(() -> com.more_recipes.even_more_recipes.weaponkit.WeaponKit.tabItems().forEach(item -> {
            if (item instanceof net.minecraft.world.item.ShieldItem) // vanilla only raises its own shield's model
                net.minecraft.client.renderer.item.ItemProperties.register(item,
                    net.minecraft.resources.ResourceLocation.withDefaultNamespace("blocking"), (stack, level, entity, seed) ->
                        entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1 : 0);
        }));
        for (var type : com.more_recipes.even_more_recipes.extension.Extensions.allTypes())
            SimpleBlockEntityVisualizer.builder(type)
                    .factory(BackShaftRenderer.visual())
                    .skipVanillaRender(be -> true)
                    .apply();
        SimpleBlockEntityVisualizer.builder(CreateEvenMoreRecipes.MECHANICAL_GUNSMITH_BE.get())
                .factory(BottomShaftRenderer.visual())
                .skipVanillaRender(be -> true)
                .apply();
        SimpleBlockEntityVisualizer.builder(CreateEvenMoreRecipes.COMPRESSED_MECHANICAL_GUNSMITH_BE.get())
                .factory(BottomShaftRenderer.visual())
                .skipVanillaRender(be -> true)
                .apply();
        // Back shaft plus the cog seen through the cage.
        SimpleBlockEntityVisualizer.builder(CreateEvenMoreRecipes.PACKAGER_DRIVE_BE.get())
                .factory(PackagerDriveRenderer.Visual::new)
                .skipVanillaRender(be -> true)
                .apply();
        // Packager hatch and tray. Like Create, keep the vanilla renderer on: it draws the package inside.
        SimpleBlockEntityVisualizer.builder(CreateEvenMoreRecipes.COMPRESSED_PACKAGER_BE.get())
                .factory(PackagerVisual::new)
                .skipVanillaRender(be -> false)
                .apply();
        // Engines, glass pipes, pumps and valves of every fluid tier; encased pipe casing connectivity.
        TieredFluidsClient.registerVisuals(event);
        com.more_recipes.even_more_recipes.smart_pump.client.SmartPumpsClient.registerVisuals(event);
        ParallelClient.registerVisuals();
        AdvancedLogisticsClient.registerVisuals(event);
        NetworkClient.registerVisuals();
        com.more_recipes.even_more_recipes.logistics2.client.Logistics2Client.registerVisuals();
        com.more_recipes.even_more_recipes.indlog.client.IndLogClient.registerVisuals(); // Industrial Logistics
        KineticClient.registerVisuals(event);
        com.more_recipes.even_more_recipes.multiblocks.client.GrandMultiblocksClient.registerVisuals();
        com.more_recipes.even_more_recipes.quartz.storm.client.QuartzStormClient.registerVisuals();
        CentrifugeClient.registerVisuals();
        AutoclaveClient.registerVisuals();
        com.more_recipes.even_more_recipes.traps.client.TrapsClient.registerVisuals();

        // Blaze head, rods and flame (BlazeBurnerVisualMixin picks the purple Ultra parts).
        SimpleBlockEntityVisualizer.builder(CreateEvenMoreRecipes.EXTREME_BLAZE_BURNER_BE.get())
                .factory(BlazeBurnerVisual::new)
                .skipVanillaRender(be -> true)
                .apply();

        // Compressed machines: millstone cog, press shaft and head.
        SimpleBlockEntityVisualizer.builder(CreateEvenMoreRecipes.COMPRESSED_MILLSTONE_BE.get())
                .factory(SingleAxisRotatingVisual.of(CompressedKineticPartials.MILLSTONE_COG))
                .skipVanillaRender(be -> false)
                .apply();
        SimpleBlockEntityVisualizer.builder(CreateEvenMoreRecipes.COMPRESSED_PRESS_BE.get())
                .factory(CompressedPressVisual::new)
                .skipVanillaRender(be -> true)
                .apply();
        SimpleBlockEntityVisualizer.builder(CreateEvenMoreRecipes.COMPRESSED_MIXER_BE.get())
                .factory(CompressedMixerVisual::new)
                .skipVanillaRender(be -> true)
                .apply();
        // The deployer's renderer still draws the held item, so it must keep running.
        SimpleBlockEntityVisualizer.builder(CreateEvenMoreRecipes.COMPRESSED_DEPLOYER_BE.get())
                .factory(DeployerVisual::new)
                .skipVanillaRender(be -> false)
                .apply();
        SimpleBlockEntityVisualizer.builder(CreateEvenMoreRecipes.COMPRESSED_CRUSHING_WHEEL_BE.get())
                .factory(SingleAxisRotatingVisual.of(CompressedKineticPartials.CRUSHING_WHEEL))
                .skipVanillaRender(be -> false)
                .apply();
        SimpleBlockEntityVisualizer.builder(CreateEvenMoreRecipes.COMPRESSED_WATER_WHEEL_BE.get())
                .factory(CompressedWaterWheelVisual::new)
                .skipVanillaRender(be -> false)
                .apply();
        SimpleBlockEntityVisualizer.builder(CreateEvenMoreRecipes.COMPRESSED_WINDMILL_BEARING_BE.get())
                .factory(BearingVisual::new)
                .skipVanillaRender(be -> false)
                .apply();
        // Frog, tongue and package (FrogportVisualMixin picks the recoloured parts). Like Create, keep the
        // vanilla renderer on: it draws the address nameplate.
        SimpleBlockEntityVisualizer.builder(CreateEvenMoreRecipes.COMPRESSED_FROGPORT_BE.get())
                .factory(FrogportVisual::new)
                .skipVanillaRender(be -> false)
                .apply();
    }

    private static void registerConnectedTextures(String blockName, CTSpriteShiftEntry ct) {
        CreateClient.MODEL_SWAPPER.getCustomBlockModels().register(
                ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, blockName),
                // SimpleCTBehaviour connects to neighbours that are the same block.
                // (EncasedCTBehaviour would also need Create's casing-connectivity registration.)
                model -> new CTModel(model, new SimpleCTBehaviour(ct)));
    }

    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {
        // Some client setup code
        CreateEvenMoreRecipes.LOGGER.info("HELLO FROM CLIENT SETUP");        CreateEvenMoreRecipes.LOGGER.info("MINECRAFT NAME >> {}", Minecraft.getInstance().getUser().getName());
    }

    @SuppressWarnings("unchecked") // the tank table registers its own type, looked up by id
    private static void registerRoofRenderer(EntityRenderersEvent.RegisterRenderers event) {
        var type = (net.minecraft.world.level.block.entity.BlockEntityType<com.more_recipes.even_more_recipes.util.tower.FluidTowerBlockEntity>)
            net.minecraft.core.registries.BuiltInRegistries.BLOCK_ENTITY_TYPE.get(net.minecraft.resources.ResourceLocation
                .fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "floating_roof_tank"));
        event.registerBlockEntityRenderer(type, com.more_recipes.even_more_recipes.fluids.scale.client.FloatingRoofRenderer::new);
    }
}
