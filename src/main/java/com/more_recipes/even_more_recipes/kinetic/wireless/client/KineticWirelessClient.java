package com.more_recipes.even_more_recipes.kinetic.wireless.client;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.kinetic.wireless.KineticWireless;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Client side of the Kinetic Transmitter and Receiver; each hook is called from KineticClient. */
public final class KineticWirelessClient {

    /** The antennas on the casings' top decks, modelled standing up and spun about Y with the block's speed. */
    public static final PartialModel TRANSMITTER_ANTENNA = PartialModel.of(
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "block/kinetic_transmitter/antenna"));
    public static final PartialModel RECEIVER_ANTENNA = PartialModel.of(
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "block/kinetic_receiver/antenna"));

    private KineticWirelessClient() {}

    /** Client mod construction: the partials above exist before models load (loading this class creates them). */
    public static void init() {}

    /**
     * Block entity renderers: always on, because they draw the frequency items; the shaft and antenna only when
     * Flywheel is off.
     */
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(KineticWireless.TRANSMITTER_BE.get(), c -> new WirelessRenderer<>(c, TRANSMITTER_ANTENNA));
        event.registerBlockEntityRenderer(KineticWireless.RECEIVER_BE.get(), c -> new WirelessRenderer<>(c, RECEIVER_ANTENNA));
    }

    /** Flywheel visuals: the shaft and the antenna. The vanilla renderer stays on for the frequency items. */
    public static void registerVisuals() {
        SimpleBlockEntityVisualizer.builder(KineticWireless.TRANSMITTER_BE.get())
            .factory((context, be, partialTick) -> new WirelessVisual<>(context, be, partialTick, TRANSMITTER_ANTENNA))
            .skipVanillaRender(be -> false)
            .apply();
        SimpleBlockEntityVisualizer.builder(KineticWireless.RECEIVER_BE.get())
            .factory((context, be, partialTick) -> new WirelessVisual<>(context, be, partialTick, RECEIVER_ANTENNA))
            .skipVanillaRender(be -> false)
            .apply();
    }
}
