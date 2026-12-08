package com.more_recipes.even_more_recipes.millworks.kinetic.client;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.millworks.kinetic.MillKinetics;
import com.simibubi.create.content.kinetics.base.ShaftRenderer;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * Client side of M10 Kinetic: the partials (created at client construction, before models load), the renderers (used
 * with Flywheel off) and the Flywheel visuals. Hooked into {@code MillworksClient} with one line.
 */
public final class MillKineticsClient {

    private static PartialModel partial(String path) {
        return PartialModel.of(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "block/millworks/" + path));
    }

    /** The Industrial Fan's steel blade and axle (Create's {@code encased_fan/propeller} with a steel texture). */
    public static final PartialModel INDUSTRIAL_FAN_BLADES = partial("industrial_fan/propeller");
    /** The Scissor Lift's platform plate and one arm bar. */
    public static final PartialModel SCISSOR_PLATE = partial("scissor_lift/plate");
    public static final PartialModel SCISSOR_BAR = partial("scissor_lift/bar");

    private MillKineticsClient() {}

    /** From the client mod constructor. */
    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(MillKineticsClient::registerRenderers);
        modEventBus.addListener(MillKineticsClient::registerVisuals);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(MillKinetics.INDUSTRIAL_FAN_BE.get(), IndustrialFanRenderer::new);
        event.registerBlockEntityRenderer(MillKinetics.BRONZE_SHAFT_BUSHING_BE.get(), ShaftRenderer::new);
        event.registerBlockEntityRenderer(MillKinetics.SCISSOR_LIFT_BE.get(), ScissorLiftRenderer::new);
    }

    private static void registerVisuals(FMLClientSetupEvent event) {
        SimpleBlockEntityVisualizer.builder(MillKinetics.INDUSTRIAL_FAN_BE.get())
            .factory(IndustrialFanRenderer.Visual::new)
            .skipVanillaRender(be -> true)
            .apply();
        SimpleBlockEntityVisualizer.builder(MillKinetics.BRONZE_SHAFT_BUSHING_BE.get())
            .factory(SingleAxisRotatingVisual::shaft)
            .skipVanillaRender(be -> true)
            .apply();
        SimpleBlockEntityVisualizer.builder(MillKinetics.SCISSOR_LIFT_BE.get())
            .factory(ScissorLiftRenderer.Visual::new)
            .skipVanillaRender(be -> true)
            .apply();
    }
}
