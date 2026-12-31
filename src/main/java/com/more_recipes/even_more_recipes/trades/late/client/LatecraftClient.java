package com.more_recipes.even_more_recipes.trades.late.client;

import com.more_recipes.even_more_recipes.trades.late.Latecraft;
import com.more_recipes.even_more_recipes.workshop.client.SpinningPartRenderer;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** The spinning parts of the three late benches (the Jacquard drum, the mixing paddle, the ice saw wheel). */
public final class LatecraftClient {

    public static final PartialModel DRUM = SpinningPartRenderer.partial("jacquard_loom/drum");
    public static final PartialModel PADDLE = SpinningPartRenderer.partial("mortar_mixer/paddle");
    public static final PartialModel SAW = SpinningPartRenderer.partial("icehouse/saw");

    private LatecraftClient() {}

    /** From {@code TradesClient.init}, during client mod construction (partials must exist before models load). */
    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(LatecraftClient::registerRenderers);
        modEventBus.addListener(LatecraftClient::registerVisuals);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        SpinningPartRenderer.register(event, Latecraft.JACQUARD_LOOM.type().get(), DRUM);
        SpinningPartRenderer.register(event, Latecraft.MORTAR_MIXER.type().get(), PADDLE);
        SpinningPartRenderer.register(event, Latecraft.ICEHOUSE.type().get(), SAW);
    }

    private static void registerVisuals(FMLClientSetupEvent event) {
        SpinningPartRenderer.visual(Latecraft.JACQUARD_LOOM.type().get(), DRUM);
        SpinningPartRenderer.visual(Latecraft.MORTAR_MIXER.type().get(), PADDLE);
        SpinningPartRenderer.visual(Latecraft.ICEHOUSE.type().get(), SAW);
    }
}
