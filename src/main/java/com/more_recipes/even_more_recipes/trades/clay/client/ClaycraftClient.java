package com.more_recipes.even_more_recipes.trades.clay.client;

import com.more_recipes.even_more_recipes.trades.clay.Claycraft;
import com.more_recipes.even_more_recipes.workshop.client.SpinningPartRenderer;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** The spinning parts of the six clay and stone benches: wheel head, mill runner, press ram, cob paddle, saw and carving arm. */
public final class ClaycraftClient {

    public static final PartialModel DISC = SpinningPartRenderer.partial("potters_wheel/disc");
    public static final PartialModel STONE = SpinningPartRenderer.partial("glaze_mill/stone");
    public static final PartialModel RAM = SpinningPartRenderer.partial("brick_press/ram");
    public static final PartialModel PADDLE = SpinningPartRenderer.partial("cob_mixer/paddle");
    public static final PartialModel SAW = SpinningPartRenderer.partial("mosaic_tile_cutter/saw");
    public static final PartialModel CHISEL = SpinningPartRenderer.partial("stone_carver/chisel");

    private ClaycraftClient() {}

    /** From {@code TradesClient.init}, during client mod construction (partials must exist before models load). */
    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(ClaycraftClient::registerRenderers);
        modEventBus.addListener(ClaycraftClient::registerVisuals);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        SpinningPartRenderer.register(event, Claycraft.POTTERS_WHEEL.type().get(), DISC);
        SpinningPartRenderer.register(event, Claycraft.GLAZE_MILL.type().get(), STONE);
        SpinningPartRenderer.register(event, Claycraft.BRICK_PRESS.type().get(), RAM);
        SpinningPartRenderer.register(event, Claycraft.COB_MIXER.type().get(), PADDLE);
        SpinningPartRenderer.register(event, Claycraft.MOSAIC_TILE_CUTTER.type().get(), SAW);
        SpinningPartRenderer.register(event, Claycraft.STONE_CARVER.type().get(), CHISEL);
    }

    private static void registerVisuals(FMLClientSetupEvent event) {
        SpinningPartRenderer.visual(Claycraft.POTTERS_WHEEL.type().get(), DISC);
        SpinningPartRenderer.visual(Claycraft.GLAZE_MILL.type().get(), STONE);
        SpinningPartRenderer.visual(Claycraft.BRICK_PRESS.type().get(), RAM);
        SpinningPartRenderer.visual(Claycraft.COB_MIXER.type().get(), PADDLE);
        SpinningPartRenderer.visual(Claycraft.MOSAIC_TILE_CUTTER.type().get(), SAW);
        SpinningPartRenderer.visual(Claycraft.STONE_CARVER.type().get(), CHISEL);
    }
}
