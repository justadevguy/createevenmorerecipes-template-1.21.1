package com.more_recipes.even_more_recipes.workshop.sifter.client;

import com.more_recipes.even_more_recipes.workshop.client.SpinningPartRenderer;
import com.more_recipes.even_more_recipes.workshop.sifter.Sifters;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** The sifters' mesh tray: a partial spinning with the shaft below (the Compressed model swaps its textures). */
public final class SifterClient {

    public static final PartialModel SIEVE = SpinningPartRenderer.partial("kinetic_sifter/sieve");
    public static final PartialModel COMPRESSED_SIEVE = SpinningPartRenderer.partial("compressed_kinetic_sifter/sieve");

    private SifterClient() {}

    /** Must run during client mod construction, before models load. */
    public static void init() {}

    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        SpinningPartRenderer.register(event, Sifters.SIFTER.type().get(), SIEVE);
        SpinningPartRenderer.register(event, Sifters.COMPRESSED_SIFTER.type().get(), COMPRESSED_SIEVE);
    }

    public static void registerVisuals() {
        SpinningPartRenderer.visual(Sifters.SIFTER.type().get(), SIEVE);
        SpinningPartRenderer.visual(Sifters.COMPRESSED_SIFTER.type().get(), COMPRESSED_SIEVE);
    }
}
