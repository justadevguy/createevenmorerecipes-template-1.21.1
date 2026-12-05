package com.more_recipes.even_more_recipes.industry.extractor.client;

import com.more_recipes.even_more_recipes.industry.extractor.Extractors;
import com.more_recipes.even_more_recipes.workshop.client.SpinningPartRenderer;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** The Enchantment Extractor's rune ring: a partial spinning with the shaft below. */
public final class ExtractorClient {

    public static final PartialModel RUNES = SpinningPartRenderer.partial("enchantment_extractor/runes");

    private ExtractorClient() {}

    /** From the client mod constructor (via {@code IndustryClient.init}): partials must exist before models load. */
    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(ExtractorClient::registerRenderers);
        modEventBus.addListener(ExtractorClient::registerVisuals);
    }

    /** Moving part when Flywheel is off. */
    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        SpinningPartRenderer.register(event, Extractors.EXTRACTOR.type().get(), RUNES);
    }

    /** Moving part when Flywheel is on. */
    private static void registerVisuals(FMLClientSetupEvent event) {
        SpinningPartRenderer.visual(Extractors.EXTRACTOR.type().get(), RUNES);
    }
}
