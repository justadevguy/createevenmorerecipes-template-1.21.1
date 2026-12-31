package com.more_recipes.even_more_recipes.logistics2.client;

import com.more_recipes.even_more_recipes.logistics2.Logistics2;
import com.more_recipes.even_more_recipes.logistics2.locker.client.ParcelLockerPartials;
import com.simibubi.create.content.logistics.packagePort.frogport.FrogportRenderer;
import com.simibubi.create.content.logistics.packagePort.frogport.FrogportVisual;
import com.simibubi.create.content.logistics.packager.PackagerRenderer;
import com.simibubi.create.content.logistics.packager.PackagerVisual;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import com.simibubi.create.content.redstone.displayLink.LinkBulbRenderer;
import com.simibubi.create.foundation.blockEntity.renderer.SmartBlockEntityRenderer;

import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Client registration for Logistics II, called from CreateEvenMoreRecipesClient. */
public final class Logistics2Client {

    /** Client mod construction, before models load. */
    public static void init() {
        ParcelLockerPartials.init();
        com.more_recipes.even_more_recipes.logistics2.cannon.client.CannonClient.init();
    }

    /** Frog, tongue and package of the Parcel Locker (FrogportVisualMixin picks the recoloured parts). */
    public static void registerVisuals() {
        // Like Create, keep the vanilla renderer on: it draws the address nameplate.
        SimpleBlockEntityVisualizer.builder(Logistics2.PARCEL_LOCKER_BE.get())
            .factory(FrogportVisual::new)
            .skipVanillaRender(be -> false)
            .apply();
        // Hatch and package of the two tank packagers, as for the Production Port.
        SimpleBlockEntityVisualizer.builder(Logistics2.FLUID_PACKAGER_BE.get())
            .factory(PackagerVisual::new)
            .skipVanillaRender(be -> false)
            .apply();
        SimpleBlockEntityVisualizer.builder(Logistics2.TANK_PORT_BE.get())
            .factory(PackagerVisual::new)
            .skipVanillaRender(be -> false)
            .apply();
        com.more_recipes.even_more_recipes.logistics2.cannon.client.CannonClient.registerVisuals();
    }

    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        // The links' glowing bulb, as Create registers it for its own Stock Link.
        event.registerBlockEntityRenderer(Logistics2.PRIORITY_LINK_BE.get(), LinkBulbRenderer::new);
        event.registerBlockEntityRenderer(Logistics2.RESERVE_LINK_BE.get(), LinkBulbRenderer::new);
        // Filter items on the sensor's and manifold's value boxes.
        event.registerBlockEntityRenderer(Logistics2.STOCK_SENSOR_BE.get(), SmartBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(Logistics2.SORTING_MANIFOLD_BE.get(), SmartBlockEntityRenderer::new);
        // Package Filters on the relabeler's and scanner's value boxes.
        event.registerBlockEntityRenderer(Logistics2.ADDRESS_RELABELER_BE.get(), SmartBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(Logistics2.PACKAGE_SCANNER_BE.get(), SmartBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(Logistics2.ORDER_READER_BE.get(), SmartBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(Logistics2.PARCEL_LOCKER_BE.get(), FrogportRenderer::new);
        event.registerBlockEntityRenderer(Logistics2.FLUID_PACKAGER_BE.get(), PackagerRenderer::new);
        event.registerBlockEntityRenderer(Logistics2.TANK_PORT_BE.get(), PackagerRenderer::new);
        event.registerBlockEntityRenderer(Logistics2.TANK_LEVEL_GAUGE_BE.get(), SmartBlockEntityRenderer::new);
        com.more_recipes.even_more_recipes.logistics2.cannon.client.CannonClient.registerRenderers(event);
    }

    private Logistics2Client() {}
}
