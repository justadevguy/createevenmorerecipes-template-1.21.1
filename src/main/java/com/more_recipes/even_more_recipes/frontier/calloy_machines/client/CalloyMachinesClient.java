package com.more_recipes.even_more_recipes.frontier.calloy_machines.client;

import com.more_recipes.even_more_recipes.frontier.calloy_machines.CalloyMachines;
import com.more_recipes.even_more_recipes.workshop.client.SpinningPartRenderer;
import com.simibubi.create.content.fluids.pipes.valve.FluidValveRenderer;
import com.simibubi.create.content.fluids.pipes.valve.FluidValveVisual;
import com.simibubi.create.content.kinetics.base.ShaftRenderer;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Client side of FR25 Calloy Machines: renderers and Flywheel visuals. */
public final class CalloyMachinesClient {

    public static final PartialModel ROLLER = SpinningPartRenderer.partial("calloy_rolling_mill/roller");
    public static final PartialModel IMPELLER = SpinningPartRenderer.partial("calloy_ore_washer/impeller");
    public static final PartialModel PLANTER_ROTOR = SpinningPartRenderer.partial("calloy_auto_planter/rotor");

    private CalloyMachinesClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(CalloyMachinesClient::registerRenderers);
        modEventBus.addListener(CalloyMachinesClient::registerVisuals);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(CalloyMachines.TORQUE_CONVERTER_BE.get(), ShaftRenderer::new);
        event.registerBlockEntityRenderer(CalloyMachines.PRESSURE_VALVE_BE.get(), FluidValveRenderer::new);
        SpinningPartRenderer.register(event, CalloyMachines.ROLLING_MILL.type().get(), ROLLER);
        SpinningPartRenderer.register(event, CalloyMachines.ORE_WASHER_BE.get(), IMPELLER);
        SpinningPartRenderer.register(event, CalloyMachines.AUTO_PLANTER_BE.get(), PLANTER_ROTOR);
    }

    private static void registerVisuals(FMLClientSetupEvent event) {
        SimpleBlockEntityVisualizer.builder(CalloyMachines.TORQUE_CONVERTER_BE.get())
            .factory(SingleAxisRotatingVisual::shaft)
            .skipVanillaRender(be -> true)
            .apply();
        SimpleBlockEntityVisualizer.builder(CalloyMachines.PRESSURE_VALVE_BE.get())
            .factory(FluidValveVisual::new)
            .skipVanillaRender(be -> true)
            .apply();
        SpinningPartRenderer.visual(CalloyMachines.ROLLING_MILL.type().get(), ROLLER);
        SpinningPartRenderer.visual(CalloyMachines.ORE_WASHER_BE.get(), IMPELLER);
        SpinningPartRenderer.visual(CalloyMachines.AUTO_PLANTER_BE.get(), PLANTER_ROTOR);
    }
}
