package com.more_recipes.even_more_recipes.logext.client;

import com.more_recipes.even_more_recipes.logext.LogExt;

import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Client side of the Logistics Extensions: the Vault Label's picture. */
public final class LogExtClient {

    private LogExtClient() {}

    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(LogExt.VAULT_LABEL.type().get(), VaultLabelRenderer::new);
    }
}
