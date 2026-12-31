package com.more_recipes.even_more_recipes.casing_expansion.client;

import com.more_recipes.even_more_recipes.casing_expansion.CasingExpansion;
import com.more_recipes.even_more_recipes.compressed_packager.client.PackagerDriveRenderer;
import com.simibubi.create.content.kinetics.base.ShaftRenderer;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorRenderer;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorVisual;
import com.simibubi.create.content.logistics.packagePort.frogport.FrogportRenderer;
import com.simibubi.create.content.logistics.packagePort.frogport.FrogportVisual;
import com.simibubi.create.content.logistics.packager.PackagerRenderer;
import com.simibubi.create.content.logistics.stockTicker.StockTickerBlockEntity;

import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * Client setup for the Casing Expansion update: renderers, Flywheel visuals, and cutout render layers.
 */
public final class CasingExpansionClient {

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(CasingExpansionClient::onClientSetup);
        modEventBus.addListener(CasingExpansionClient::registerRenderers);
    }

    private static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            // Cutout layers for framed glass and open logistics blocks
            ItemBlockRenderTypes.setRenderLayer(CasingExpansion.CAST_IRON_FRAMED_GLASS.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(CasingExpansion.STEEL_FRAMED_GLASS.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(CasingExpansion.TITANIUM_FRAMED_GLASS.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(CasingExpansion.CAST_IRON_CHAIN_CONVEYOR.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(CasingExpansion.STEEL_CHAIN_CONVEYOR.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(CasingExpansion.TITANIUM_CHAIN_CONVEYOR.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(CasingExpansion.STEEL_PACKAGER_DRIVE.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(CasingExpansion.TITANIUM_PACKAGER_DRIVE.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(CasingExpansion.CAST_IRON_FROGPORT.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(CasingExpansion.STEEL_FROGPORT.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(CasingExpansion.TITANIUM_FROGPORT.get(), RenderType.cutout());

            // Flywheel visuals
            SimpleBlockEntityVisualizer.builder(CasingExpansion.CAST_IRON_CHAIN_CONVEYOR_BE.get())
                .factory(ChainConveyorVisual::new).apply();
            SimpleBlockEntityVisualizer.builder(CasingExpansion.STEEL_CHAIN_CONVEYOR_BE.get())
                .factory(ChainConveyorVisual::new).apply();
            SimpleBlockEntityVisualizer.builder(CasingExpansion.TITANIUM_CHAIN_CONVEYOR_BE.get())
                .factory(ChainConveyorVisual::new).apply();

            SimpleBlockEntityVisualizer.builder(CasingExpansion.STEEL_PACKAGER_DRIVE_BE.get())
                .factory(PackagerDriveRenderer.Visual::new).apply();
            SimpleBlockEntityVisualizer.builder(CasingExpansion.TITANIUM_PACKAGER_DRIVE_BE.get())
                .factory(PackagerDriveRenderer.Visual::new).apply();

            SimpleBlockEntityVisualizer.builder(CasingExpansion.CAST_IRON_FROGPORT_BE.get())
                .factory(FrogportVisual::new).apply();
            SimpleBlockEntityVisualizer.builder(CasingExpansion.STEEL_FROGPORT_BE.get())
                .factory(FrogportVisual::new).apply();
            SimpleBlockEntityVisualizer.builder(CasingExpansion.TITANIUM_FROGPORT_BE.get())
                .factory(FrogportVisual::new).apply();
        });
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(CasingExpansion.CAST_IRON_CHAIN_CONVEYOR_BE.get(), ChainConveyorRenderer::new);
        event.registerBlockEntityRenderer(CasingExpansion.STEEL_CHAIN_CONVEYOR_BE.get(), ChainConveyorRenderer::new);
        event.registerBlockEntityRenderer(CasingExpansion.TITANIUM_CHAIN_CONVEYOR_BE.get(), ChainConveyorRenderer::new);

        event.registerBlockEntityRenderer(CasingExpansion.CAST_IRON_PACKAGER_BE.get(), PackagerRenderer::new);
        event.registerBlockEntityRenderer(CasingExpansion.CAST_IRON_REPACKAGER_BE.get(), PackagerRenderer::new);
        event.registerBlockEntityRenderer(CasingExpansion.STEEL_PACKAGER_BE.get(), PackagerRenderer::new);
        event.registerBlockEntityRenderer(CasingExpansion.TITANIUM_PACKAGER_BE.get(), PackagerRenderer::new);

        event.registerBlockEntityRenderer(CasingExpansion.STEEL_PACKAGER_DRIVE_BE.get(), PackagerDriveRenderer::new);
        event.registerBlockEntityRenderer(CasingExpansion.TITANIUM_PACKAGER_DRIVE_BE.get(), PackagerDriveRenderer::new);

        event.registerBlockEntityRenderer(CasingExpansion.CAST_IRON_FROGPORT_BE.get(), FrogportRenderer::new);
        event.registerBlockEntityRenderer(CasingExpansion.STEEL_FROGPORT_BE.get(), FrogportRenderer::new);
        event.registerBlockEntityRenderer(CasingExpansion.TITANIUM_FROGPORT_BE.get(), FrogportRenderer::new);

        event.registerBlockEntityRenderer(CasingExpansion.CAST_IRON_STABILIZER_BE.get(), ShaftRenderer::new);
        event.registerBlockEntityRenderer(CasingExpansion.CAST_IRON_COMPACTOR_BE.get(), ShaftRenderer::new);
        event.registerBlockEntityRenderer(CasingExpansion.CAST_IRON_SLAG_SEPARATOR_BE.get(), ShaftRenderer::new);
        event.registerBlockEntityRenderer(CasingExpansion.STEEL_HEAVY_GEARBOX_BE.get(), ShaftRenderer::new);
        event.registerBlockEntityRenderer(CasingExpansion.STEEL_ROTARY_PACKER_BE.get(), ShaftRenderer::new);
        event.registerBlockEntityRenderer(CasingExpansion.TITANIUM_KINETIC_BOOSTER_BE.get(), ShaftRenderer::new);
        event.registerBlockEntityRenderer(CasingExpansion.TITANIUM_MICRO_ASSEMBLER_BE.get(), ShaftRenderer::new);
    }

    private CasingExpansionClient() {}
}
