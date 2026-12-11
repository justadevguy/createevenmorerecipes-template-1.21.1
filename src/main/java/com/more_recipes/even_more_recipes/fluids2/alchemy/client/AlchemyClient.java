package com.more_recipes.even_more_recipes.fluids2.alchemy.client;

import com.more_recipes.even_more_recipes.fluids2.brewing.client.BrewingClient;
import com.more_recipes.even_more_recipes.fluids2.nitrator.Nitrating;
import com.more_recipes.even_more_recipes.fluids2.propellant.Propellants;
import com.more_recipes.even_more_recipes.fluids2.propellant.PropellantMixing;

import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Client side of stage X5: Kettle shafts of the shaft-driven machines and the thrown flask's renderer. */
public final class AlchemyClient {

    private AlchemyClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(AlchemyClient::registerRenderers);
        modEventBus.addListener(AlchemyClient::clientSetup);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        BrewingClient.registerRenderer(event, Nitrating.NITRATOR_BE.get());
        BrewingClient.registerRenderer(event, PropellantMixing.PROPELLANT_MIXER_BE.get());
        event.registerEntityRenderer(Propellants.FLASK.get(), ThrownItemRenderer::new);
    }

    private static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            BrewingClient.visual(Nitrating.NITRATOR_BE.get());
            BrewingClient.visual(PropellantMixing.PROPELLANT_MIXER_BE.get());
        });
    }
}
