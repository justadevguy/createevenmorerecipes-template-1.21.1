package com.more_recipes.even_more_recipes.postal.client;

import com.more_recipes.even_more_recipes.postal.PostalMail;
import com.more_recipes.even_more_recipes.postal.PostalPackets;
import com.more_recipes.even_more_recipes.postal.frog.PostalFrogs;
import com.more_recipes.even_more_recipes.postal.stamp.AddressBookItem;

import com.simibubi.create.content.logistics.packagePort.frogport.FrogportRenderer;
import com.simibubi.create.content.logistics.packagePort.frogport.FrogportVisual;

import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;

/** Client side of the Postal update: sneak + scroll cycles the Address Book in the main hand; cart, shelf and frogport renderers. */
public final class PostalClient {

    private PostalClient() {}

    public static void init(IEventBus modEventBus) {
        PostalFrogPartials.init();
        NeoForge.EVENT_BUS.addListener(PostalClient::onScroll);
        modEventBus.addListener(PostalClient::registerRenderers);
        modEventBus.addListener(PostalClient::clientSetup);
    }

    /** The Stock Link Compass needle: the vanilla compass {@code angle}, aimed at the stored untracked lodestone target. */
    private static void clientSetup(net.neoforged.fml.event.lifecycle.FMLClientSetupEvent event) {
        event.enqueueWork(() -> net.minecraft.client.renderer.item.ItemProperties.register(
            com.more_recipes.even_more_recipes.postal.PostalGauges.STOCK_LINK_COMPASS.get(),
            net.minecraft.resources.ResourceLocation.withDefaultNamespace("angle"),
            new net.minecraft.client.renderer.item.CompassItemPropertyFunction((level, stack, entity) -> {
                net.minecraft.world.item.component.LodestoneTracker tracker =
                    stack.get(net.minecraft.core.component.DataComponents.LODESTONE_TRACKER);
                return tracker == null ? null : tracker.target().orElse(null);
            })));
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(PostalMail.PARCEL_CART_ENTITY.get(), ctx -> new PostalCartRenderer(ctx, ModelLayers.MINECART));
        event.registerEntityRenderer(PostalMail.FREIGHT_CART_ENTITY.get(), ctx -> new PostalCartRenderer(ctx, ModelLayers.MINECART));
        event.registerBlockEntityRenderer(PostalMail.PACKAGE_SHELF_BE.get(), PackageShelfRenderer::new);
        event.registerBlockEntityRenderer(com.more_recipes.even_more_recipes.postal.PostalShops.PRICE_BOARD_BE.get(), PriceBoardRenderer::new);
        // Chat 3 frogports: frog, tongue and package (the render mixins pick the recoloured parts); like Create, the vanilla
        // renderer stays on for the address nameplate.
        event.registerBlockEntityRenderer(PostalFrogs.FROGPORT_BE.get(), FrogportRenderer::new);
        event.registerBlockEntityRenderer(PostalFrogs.RELAY_FROGPORT_BE.get(), FrogportRenderer::new);
        SimpleBlockEntityVisualizer.builder(PostalFrogs.FROGPORT_BE.get()).factory(FrogportVisual::new).skipVanillaRender(be -> false).apply();
        SimpleBlockEntityVisualizer.builder(PostalFrogs.RELAY_FROGPORT_BE.get()).factory(FrogportVisual::new).skipVanillaRender(be -> false).apply();
    }

    private static void onScroll(InputEvent.MouseScrollingEvent event) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || mc.screen != null || !player.isShiftKeyDown() || !(player.getMainHandItem().getItem() instanceof AddressBookItem))
            return;
        double dy = event.getScrollDeltaY();
        if (dy == 0)
            return;
        event.setCanceled(true);
        PacketDistributor.sendToServer(new PostalPackets.CycleBook(dy > 0 ? -1 : 1));
    }
}
