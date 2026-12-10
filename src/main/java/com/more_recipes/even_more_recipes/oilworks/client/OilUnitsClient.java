package com.more_recipes.even_more_recipes.oilworks.client;

import com.more_recipes.even_more_recipes.fluids.steelb.client.TopShaftRenderer;
import com.more_recipes.even_more_recipes.oilworks.blending.BlendingTanks;
import com.more_recipes.even_more_recipes.oilworks.desalter.Desalters;
import com.more_recipes.even_more_recipes.oilworks.fcc.CatalyticCrackers;

import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * Client registration of the Oil Works process units (S1): the top half-shaft of the kinetic ones (Fluid Catalytic
 * Cracker, Desalter, Fuel Blending Tank, their Compressed tiers and the row masters; lanes take no shaft).
 */
public final class OilUnitsClient {

    private OilUnitsClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(OilUnitsClient::registerRenderers);
        modEventBus.addListener(OilUnitsClient::clientSetup);
    }

    private static BlockEntityType<?>[] shaftTypes() {
        return new BlockEntityType<?>[] {
            CatalyticCrackers.BE.get(), CatalyticCrackers.COMPRESSED_BE.get(),
            CatalyticCrackers.PARALLEL.masterType().get(), CatalyticCrackers.ROUTED.masterType().get(),
            Desalters.BE.get(), Desalters.COMPRESSED_BE.get(),
            BlendingTanks.BE.get(), BlendingTanks.COMPRESSED_BE.get(),
            BlendingTanks.PARALLEL.masterType().get(), BlendingTanks.ROUTED.masterType().get()};
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        for (BlockEntityType type : shaftTypes())
            event.registerBlockEntityRenderer(type, TopShaftRenderer::new);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            for (BlockEntityType type : shaftTypes())
                SimpleBlockEntityVisualizer.builder(type).factory(TopShaftRenderer.visual()).skipVanillaRender(be -> true).apply();
        });
    }
}
