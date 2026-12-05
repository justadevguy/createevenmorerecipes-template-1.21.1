package com.more_recipes.even_more_recipes.industry.salvager.client;

import com.more_recipes.even_more_recipes.industry.salvager.Salvagers;
import com.more_recipes.even_more_recipes.workshop.client.SpinningPartRenderer;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** The Salvagers' blade: a partial spinning with the shaft below (the Compressed model swaps its textures). */
public final class SalvagerClient {

    public static final PartialModel BLADE = SpinningPartRenderer.partial("salvager/blade");
    public static final PartialModel COMPRESSED_BLADE = SpinningPartRenderer.partial("compressed_salvager/blade");

    private SalvagerClient() {}

    /** From the client mod constructor (via {@code IndustryClient.init}): partials must exist before models load. */
    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(SalvagerClient::registerRenderers);
        modEventBus.addListener(SalvagerClient::registerVisuals);
    }

    /** Moving part when Flywheel is off. */
    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        SpinningPartRenderer.register(event, Salvagers.SALVAGER.type().get(), BLADE);
        SpinningPartRenderer.register(event, Salvagers.COMPRESSED_SALVAGER.type().get(), COMPRESSED_BLADE);
    }

    /** Moving part when Flywheel is on. */
    private static void registerVisuals(FMLClientSetupEvent event) {
        SpinningPartRenderer.visual(Salvagers.SALVAGER.type().get(), BLADE);
        SpinningPartRenderer.visual(Salvagers.COMPRESSED_SALVAGER.type().get(), COMPRESSED_BLADE);
    }
}
