package com.more_recipes.even_more_recipes.trades.forage.client;

import com.more_recipes.even_more_recipes.trades.forage.Foragecraft;
import com.more_recipes.even_more_recipes.workshop.client.SpinningPartRenderer;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** The spinning parts of the six food, forest and fowl benches: rollers, press screw, sap paddle, feeder, sieve drum and weir wheel. */
public final class ForagecraftClient {

    public static final PartialModel ROLLERS = SpinningPartRenderer.partial("cane_crusher/rollers");
    public static final PartialModel SCREW = SpinningPartRenderer.partial("silage_clamp/screw");
    public static final PartialModel PADDLE = SpinningPartRenderer.partial("sap_boiler/paddle");
    public static final PartialModel FEEDER = SpinningPartRenderer.partial("dovecote/feeder");
    public static final PartialModel DRUM = SpinningPartRenderer.partial("flour_bolter/drum");
    public static final PartialModel WHEEL = SpinningPartRenderer.partial("fish_weir/wheel");

    private ForagecraftClient() {}

    /** From {@code TradesClient.init}, during client mod construction (partials must exist before models load). */
    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(ForagecraftClient::registerRenderers);
        modEventBus.addListener(ForagecraftClient::registerVisuals);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        SpinningPartRenderer.register(event, Foragecraft.CANE_CRUSHER.type().get(), ROLLERS);
        SpinningPartRenderer.register(event, Foragecraft.SILAGE_CLAMP.type().get(), SCREW);
        SpinningPartRenderer.register(event, Foragecraft.SAP_BOILER.type().get(), PADDLE);
        SpinningPartRenderer.register(event, Foragecraft.DOVECOTE.type().get(), FEEDER);
        SpinningPartRenderer.register(event, Foragecraft.FLOUR_BOLTER.type().get(), DRUM);
        SpinningPartRenderer.register(event, Foragecraft.FISH_WEIR.type().get(), WHEEL);
    }

    private static void registerVisuals(FMLClientSetupEvent event) {
        SpinningPartRenderer.visual(Foragecraft.CANE_CRUSHER.type().get(), ROLLERS);
        SpinningPartRenderer.visual(Foragecraft.SILAGE_CLAMP.type().get(), SCREW);
        SpinningPartRenderer.visual(Foragecraft.SAP_BOILER.type().get(), PADDLE);
        SpinningPartRenderer.visual(Foragecraft.DOVECOTE.type().get(), FEEDER);
        SpinningPartRenderer.visual(Foragecraft.FLOUR_BOLTER.type().get(), DRUM);
        SpinningPartRenderer.visual(Foragecraft.FISH_WEIR.type().get(), WHEEL);
    }
}
