package com.more_recipes.even_more_recipes.transport.client;

import com.more_recipes.even_more_recipes.transport.Transport;
import com.more_recipes.even_more_recipes.transport.TransportTier;
import com.simibubi.create.CreateClient;
import com.simibubi.create.content.logistics.chute.ChuteRenderer;
import com.simibubi.create.content.logistics.depot.DepotRenderer;
import com.simibubi.create.foundation.block.connected.CTModel;
import com.simibubi.create.content.logistics.funnel.FunnelRenderer;
import com.simibubi.create.content.logistics.funnel.FunnelVisual;
import com.simibubi.create.content.logistics.tunnel.BeltTunnelRenderer;
import com.simibubi.create.content.logistics.tunnel.BeltTunnelVisual;

import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Client side of the Transportation and Storage update: Create's renderers and visuals on the tier block entity types. */
public final class TransportClient {

    private TransportClient() {}

    /** From the client mod constructor. */
    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(TransportClient::registerRenderers);
        // connected textures of the metal vaults (the sprite shifts must exist before the atlases load)
        for (TransportTier tier : TransportTier.values()) {
            var ct = new TierVaultCT(tier.id("vault"));
            CreateClient.MODEL_SWAPPER.getCustomBlockModels().register(Transport.VAULTS.get(tier).getId(), model -> new CTModel(model, ct));
        }
        // connected tops of the metal tunnels
        for (TransportTier tier : TransportTier.values()) {
            var ct = new TierTunnelCT(tier.id("tunnel"));
            CreateClient.MODEL_SWAPPER.getCustomBlockModels().register(Transport.TUNNELS.get(tier).getId(), model -> new CTModel(model, ct));
        }
        var locked = new TierVaultCT("locked_vault");
        CreateClient.MODEL_SWAPPER.getCustomBlockModels().register(Transport.LOCKED_VAULT.getId(), model -> new CTModel(model, locked));
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        for (TransportTier tier : TransportTier.values()) {
            if (tier != TransportTier.STEEL)
                event.registerBlockEntityRenderer(Transport.CHUTE_BES.get(tier).get(), ChuteRenderer::new);
            event.registerBlockEntityRenderer(Transport.SMART_CHUTE_BES.get(tier).get(), com.simibubi.create.content.logistics.chute.SmartChuteRenderer::new);
            event.registerBlockEntityRenderer(Transport.DEPOT_BES.get(tier).get(), DepotRenderer::new);
            event.registerBlockEntityRenderer(Transport.FUNNEL_BES.get(tier).get(), FunnelRenderer::new);
            event.registerBlockEntityRenderer(Transport.TUNNEL_BES.get(tier).get(), BeltTunnelRenderer::new);
        }
    }

    /** In {@code FMLClientSetupEvent}'s {@code enqueueWork}. */
    public static void registerVisuals() {
        for (TransportTier tier : TransportTier.values()) {
            SimpleBlockEntityVisualizer.builder(Transport.FUNNEL_BES.get(tier).get()).factory(FunnelVisual::new)
                .skipVanillaRender(be -> false).apply();
            SimpleBlockEntityVisualizer.builder(Transport.TUNNEL_BES.get(tier).get()).factory(BeltTunnelVisual::new)
                .skipVanillaRender(be -> false).apply();
        }
    }
}
