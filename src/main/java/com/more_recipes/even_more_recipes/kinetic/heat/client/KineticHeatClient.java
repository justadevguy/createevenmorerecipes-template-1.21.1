package com.more_recipes.even_more_recipes.kinetic.heat.client;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.kinetic.bearing.client.SteelBearingRenderer;
import com.more_recipes.even_more_recipes.kinetic.bearing.client.SteelBearingVisual;
import com.more_recipes.even_more_recipes.kinetic.heat.KineticHeat;
import com.simibubi.create.content.kinetics.base.ShaftRenderer;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Client side of the Friction Heater and the Steel Mechanical Bearing; each hook is called from KineticClient. */
public final class KineticHeatClient {

    /** The Steel Mechanical Bearing's turning top plate (a copy of Create's partial with the steel texture). */
    public static final PartialModel STEEL_BEARING_TOP = PartialModel.of(
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "block/steel_mechanical_bearing/top"));

    private KineticHeatClient() {}

    /** Client mod construction: the partial above exists before models load (loading this class creates it). */
    public static void init() {}

    /** Fallback rendering, used when Flywheel instancing is turned off. */
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(KineticHeat.FRICTION_HEATER_BE.get(), ShaftRenderer::new);
        event.registerBlockEntityRenderer(KineticHeat.STEEL_MECHANICAL_BEARING_BE.get(), SteelBearingRenderer::new);
    }

    /** Flywheel visuals. */
    public static void registerVisuals() {
        SimpleBlockEntityVisualizer.builder(KineticHeat.FRICTION_HEATER_BE.get())
            .factory(SingleAxisRotatingVisual::shaft)
            .skipVanillaRender(be -> true)
            .apply();
        SimpleBlockEntityVisualizer.builder(KineticHeat.STEEL_MECHANICAL_BEARING_BE.get())
            .factory(SteelBearingVisual::new)
            .skipVanillaRender(be -> true)
            .apply();
    }
}
