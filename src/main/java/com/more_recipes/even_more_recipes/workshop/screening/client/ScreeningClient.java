package com.more_recipes.even_more_recipes.workshop.screening.client;

import com.more_recipes.even_more_recipes.workshop.screening.Screening;
import com.more_recipes.even_more_recipes.workshop.sifter.client.SifterClient;
import com.more_recipes.even_more_recipes.workshop.sifter.client.SifterRenderer;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines;

public final class ScreeningClient {

    private ScreeningClient() {}

    public static void init() {}

    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(Screening.DECK_SIFTER.type().get(),
            context -> new SifterRenderer(context, SifterClient.SIEVE));
        event.registerBlockEntityRenderer(Screening.COMPRESSED_DECK_SIFTER.type().get(),
            context -> new SifterRenderer(context, SifterClient.COMPRESSED_SIEVE));
        event.registerBlockEntityRenderer(SupercompressedMachines.DECK_SIFTER.type().get(),
            context -> new SifterRenderer(context, SifterClient.SUPER_SIEVE));
    }

    public static void registerVisuals() {
        SifterClient.visual(Screening.DECK_SIFTER.type().get(), SifterClient.SIEVE);
        SifterClient.visual(Screening.COMPRESSED_DECK_SIFTER.type().get(), SifterClient.COMPRESSED_SIEVE);
        SifterClient.visual(SupercompressedMachines.DECK_SIFTER.type().get(), SifterClient.SUPER_SIEVE);
    }
}
