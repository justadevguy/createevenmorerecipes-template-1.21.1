package com.more_recipes.even_more_recipes.tacz.arsenal;

import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Client-side renderers for TaCZ Arsenal entities. */
public final class TaczArsenalClient {

    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(TaczArsenal.THROWN_GRENADE.get(), ThrownItemRenderer::new);
    }

    private TaczArsenalClient() {}
}
