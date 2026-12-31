package com.more_recipes.even_more_recipes.fluids2.juicing.client;

import com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines;
import com.more_recipes.even_more_recipes.fluids2.juicing.Juicing;
import com.more_recipes.even_more_recipes.workshop.client.SpinningPartRenderer;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** The Juice Press's screw and capstan bars: a partial spinning with the shaft below (the Seed Oil Press's pattern). */
public final class JuiceClient {

    public static final PartialModel SCREW = SpinningPartRenderer.partial("juice_press/screw");
    public static final PartialModel COMPRESSED_SCREW = SpinningPartRenderer.partial("compressed_juice_press/screw");
    public static final PartialModel SUPER_SCREW = SpinningPartRenderer.partial("supercompressed_juice_press/screw");

    private JuiceClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(JuiceClient::registerRenderers);
        modEventBus.addListener(JuiceClient::clientSetup);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        SpinningPartRenderer.register(event, Juicing.PRESS.type().get(), SCREW);
        SpinningPartRenderer.register(event, Juicing.COMPRESSED_PRESS.type().get(), COMPRESSED_SCREW);
        SpinningPartRenderer.register(event, SupercompressedMachines.JUICE_PRESS.type().get(), SUPER_SCREW);
    }

    private static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            SpinningPartRenderer.visual(Juicing.PRESS.type().get(), SCREW);
            SpinningPartRenderer.visual(Juicing.COMPRESSED_PRESS.type().get(), COMPRESSED_SCREW);
            SpinningPartRenderer.visual(SupercompressedMachines.JUICE_PRESS.type().get(), SUPER_SCREW);
        });
    }
}
