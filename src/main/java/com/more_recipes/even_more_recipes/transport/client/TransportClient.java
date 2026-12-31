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
        for (var kind : com.more_recipes.even_more_recipes.transport.router.RouterKind.values())
            if (kind.hasFlaps())
                event.registerBlockEntityRenderer(Transport.ROUTER_BES.get(kind).get(), RouterRenderer::new);
    }

    /**
     * Cutout layer for the blocks whose models have see-through texels (the funnel and tunnel openings, the chute holes), as Create
     * gives its own funnels and chutes. Without it the holes render solid black and hide the flaps' backing.
     * In {@code FMLClientSetupEvent}'s {@code enqueueWork}.
     */
    public static void registerRenderLayers() {
        var cutout = net.minecraft.client.renderer.RenderType.cutoutMipped();
        for (TransportTier tier : TransportTier.values()) {
            net.minecraft.client.renderer.ItemBlockRenderTypes.setRenderLayer(Transport.FUNNELS.get(tier).get(), cutout);
            net.minecraft.client.renderer.ItemBlockRenderTypes.setRenderLayer(Transport.BELT_FUNNELS.get(tier).get(), cutout);
            net.minecraft.client.renderer.ItemBlockRenderTypes.setRenderLayer(Transport.TUNNELS.get(tier).get(), cutout);
            var chute = Transport.CHUTES.get(tier);
            if (chute != null) net.minecraft.client.renderer.ItemBlockRenderTypes.setRenderLayer(chute.get(), cutout);
            var smartChute = Transport.SMART_CHUTES.get(tier);
            if (smartChute != null) net.minecraft.client.renderer.ItemBlockRenderTypes.setRenderLayer(smartChute.get(), cutout);
        }
        for (var router : Transport.ROUTERS.values())
            net.minecraft.client.renderer.ItemBlockRenderTypes.setRenderLayer(router.get(), cutout);
    }

    /** In {@code FMLClientSetupEvent}'s {@code enqueueWork}. */
    public static void registerVisuals() {
        for (TransportTier tier : TransportTier.values()) {
            SimpleBlockEntityVisualizer.builder(Transport.FUNNEL_BES.get(tier).get()).factory(FunnelVisual::new)
                .skipVanillaRender(be -> false).apply();
            SimpleBlockEntityVisualizer.builder(Transport.TUNNEL_BES.get(tier).get()).factory(BeltTunnelVisual::new)
                .skipVanillaRender(be -> false).apply();
        }
        for (var kind : com.more_recipes.even_more_recipes.transport.router.RouterKind.values())
            if (kind.hasFlaps())
                SimpleBlockEntityVisualizer.builder(Transport.ROUTER_BES.get(kind).get()).factory(RouterVisual::new)
                    .skipVanillaRender(be -> false).apply();
    }
}
