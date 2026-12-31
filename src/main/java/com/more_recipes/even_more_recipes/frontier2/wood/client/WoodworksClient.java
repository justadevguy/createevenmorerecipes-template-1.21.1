package com.more_recipes.even_more_recipes.frontier2.wood.client;

import com.more_recipes.even_more_recipes.frontier2.wood.Woodworks;
import com.more_recipes.even_more_recipes.workshop.client.SpinningPartRenderer;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** The spinning parts of the Wood Chipper (blade drum), Planer (cutter head), Cooper's Bench (hoop wheel) and Stone Dresser (chisel head). */
public final class WoodworksClient {

    public static final PartialModel DRUM = SpinningPartRenderer.partial("wood_chipper/drum");
    public static final PartialModel CUTTER = SpinningPartRenderer.partial("planer/cutter");
    public static final PartialModel WHEEL = SpinningPartRenderer.partial("coopers_bench/wheel");
    public static final PartialModel CHISEL = SpinningPartRenderer.partial("stone_dresser/chisel");

    private WoodworksClient() {}

    /** From {@code Frontier2Client.init}, during client mod construction (partials must exist before models load). */
    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(WoodworksClient::registerRenderers);
        modEventBus.addListener(WoodworksClient::registerVisuals);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        SpinningPartRenderer.register(event, Woodworks.WOOD_CHIPPER.type().get(), DRUM);
        SpinningPartRenderer.register(event, Woodworks.PLANER.type().get(), CUTTER);
        SpinningPartRenderer.register(event, Woodworks.COOPERS_BENCH.type().get(), WHEEL);
        SpinningPartRenderer.register(event, Woodworks.STONE_DRESSER.type().get(), CHISEL);
    }

    private static void registerVisuals(FMLClientSetupEvent event) {
        SpinningPartRenderer.visual(Woodworks.WOOD_CHIPPER.type().get(), DRUM);
        SpinningPartRenderer.visual(Woodworks.PLANER.type().get(), CUTTER);
        SpinningPartRenderer.visual(Woodworks.COOPERS_BENCH.type().get(), WHEEL);
        SpinningPartRenderer.visual(Woodworks.STONE_DRESSER.type().get(), CHISEL);
    }
}
