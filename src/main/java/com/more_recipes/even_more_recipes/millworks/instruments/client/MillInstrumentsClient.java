package com.more_recipes.even_more_recipes.millworks.instruments.client;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.millworks.instruments.MillInstruments;
import com.more_recipes.even_more_recipes.workshop.client.SpinningPartRenderer;
import com.simibubi.create.content.kinetics.crank.HandCrankRenderer;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Client side of the Instruments (M9): partial models, block entity renderers and the Handwheel's Flywheel visual. */
public final class MillInstrumentsClient {

    private static PartialModel partial(String path) {
        return PartialModel.of(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "block/millworks/instruments/" + path));
    }

    public static final PartialModel CLOCK_HOUR = partial("tower_clock_hour");
    public static final PartialModel CLOCK_MINUTE = partial("tower_clock_minute");
    public static final PartialModel TELEGRAPH_LEVER = partial("engine_order_telegraph_lever");
    public static final PartialModel VANE = partial("weather_vane_rooster");
    public static final PartialModel NEEDLE = partial("barometer_needle");
    public static final PartialModel ANEMOMETER_ROTOR = partial("anemometer_rotor");
    public static final PartialModel HANDWHEEL_BASE = partial("bronze_handwheel_base");
    public static final PartialModel HANDWHEEL_WHEEL = partial("bronze_handwheel_wheel");

    private MillInstrumentsClient() {}

    /** From {@code MillworksClient.init}: loading this class creates the partials, which must exist before models load. */
    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(MillInstrumentsClient::registerRenderers);
        modEventBus.addListener(MillInstrumentsClient::registerVisuals);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(MillInstruments.TOWER_CLOCK_BE.get(), TowerClockRenderer::new);
        event.registerBlockEntityRenderer(MillInstruments.ENGINE_ORDER_TELEGRAPH_BE.get(), TelegraphRenderer::new);
        event.registerBlockEntityRenderer(MillInstruments.WEATHER_VANE_BE.get(), WeatherVaneRenderer::new);
        event.registerBlockEntityRenderer(MillInstruments.BAROMETER_BE.get(), BarometerRenderer::new);
        SpinningPartRenderer.register(event, MillInstruments.ANEMOMETER_BE.get(), ANEMOMETER_ROTOR);
        event.registerBlockEntityRenderer(MillInstruments.BRONZE_HANDWHEEL_BE.get(), HandCrankRenderer::new);
    }

    private static void registerVisuals(FMLClientSetupEvent event) {
        SpinningPartRenderer.visual(MillInstruments.ANEMOMETER_BE.get(), ANEMOMETER_ROTOR);
        SimpleBlockEntityVisualizer.builder(MillInstruments.BRONZE_HANDWHEEL_BE.get())
            .factory(HandwheelVisual::new)
            .skipVanillaRender(be -> false)
            .apply();
    }
}
