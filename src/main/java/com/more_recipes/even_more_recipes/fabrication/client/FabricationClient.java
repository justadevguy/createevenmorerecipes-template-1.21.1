package com.more_recipes.even_more_recipes.fabrication.client;

import com.more_recipes.even_more_recipes.fabrication.caster.client.CasterClient;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * Client side of the Fabrication update. Each machine adds ONE line per method (its own {@code <machine>/client/}
 * class does the work), so parallel stages only add lines.
 */
public final class FabricationClient {

    private FabricationClient() {}

    /** From the client mod constructor: partial models must exist before models load. */
    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(FabricationClient::registerRenderers);
        modEventBus.addListener(FabricationClient::registerVisuals);
        // stage hooks: one line per machine
        com.more_recipes.even_more_recipes.fabrication.stamping.client.StampingClient.init();
        com.more_recipes.even_more_recipes.fabrication.hobber.client.HobberClient.init();
        CasterClient.init(modEventBus);
        com.more_recipes.even_more_recipes.fabrication.extruder.client.ExtruderClient.init(modEventBus);
        com.more_recipes.even_more_recipes.fabrication.sand_caster.client.SandCasterClient.init(modEventBus);
        com.more_recipes.even_more_recipes.bitsbobs.client.BitsBobsClient.init(modEventBus);
        com.more_recipes.even_more_recipes.industry5.client.Industry5Client.init();
    }

    /** Moving parts when Flywheel is off. */
    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        // stage hooks: one line per machine
        com.more_recipes.even_more_recipes.fabrication.stamping.client.StampingClient.registerRenderers(event);
        com.more_recipes.even_more_recipes.fabrication.hobber.client.HobberClient.registerRenderers(event);
        com.more_recipes.even_more_recipes.bitsbobs.client.BitsBobsClient.registerRenderers(event);
        com.more_recipes.even_more_recipes.industry5.client.Industry5Client.registerRenderers(event);
        com.more_recipes.even_more_recipes.components.client.ComponentsClient.registerRenderers(event);
    }

    /** Flywheel visuals. */
    private static void registerVisuals(FMLClientSetupEvent event) {
        // stage hooks: one line per machine
        com.more_recipes.even_more_recipes.fabrication.stamping.client.StampingClient.registerVisuals();
        com.more_recipes.even_more_recipes.fabrication.hobber.client.HobberClient.registerVisuals();
        com.more_recipes.even_more_recipes.bitsbobs.client.BitsBobsClient.registerVisuals();
        com.more_recipes.even_more_recipes.industry5.client.Industry5Client.registerVisuals();
        com.more_recipes.even_more_recipes.components.client.ComponentsClient.registerVisuals();
    }
}
