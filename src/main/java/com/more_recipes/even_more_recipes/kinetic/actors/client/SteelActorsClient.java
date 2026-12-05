package com.more_recipes.even_more_recipes.kinetic.actors.client;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.kinetic.actors.SteelActors;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.contraptions.render.ActorVisual;
import com.simibubi.create.content.contraptions.render.ContraptionMatrices;
import com.simibubi.create.content.kinetics.base.OrientedRotatingVisual;
import com.simibubi.create.content.kinetics.saw.SawVisual;
import com.simibubi.create.foundation.virtualWorld.VirtualRenderWorld;

import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * Client side of the steel actors. The moving parts are our own recoloured partials (created here, so they exist
 * before models load: {@link #init()} runs from the client constructor), drawn by copies of Create's renderers and
 * actor visuals that take the partial from this class.
 */
public final class SteelActorsClient {

    private static PartialModel partial(String path) {
        return PartialModel.of(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "block/" + path));
    }

    public static final PartialModel DRILL_HEAD = partial("steel_drill/head");
    public static final PartialModel HARVESTER_BLADE = partial("steel_harvester/blade");
    public static final PartialModel SAW_BLADE_HORIZONTAL_ACTIVE = partial("steel_saw/blade_horizontal_active");
    public static final PartialModel SAW_BLADE_HORIZONTAL_INACTIVE = partial("steel_saw/blade_horizontal_inactive");
    public static final PartialModel SAW_BLADE_HORIZONTAL_REVERSED = partial("steel_saw/blade_horizontal_reversed");
    public static final PartialModel SAW_BLADE_VERTICAL_ACTIVE = partial("steel_saw/blade_vertical_active");
    public static final PartialModel SAW_BLADE_VERTICAL_INACTIVE = partial("steel_saw/blade_vertical_inactive");
    public static final PartialModel SAW_BLADE_VERTICAL_REVERSED = partial("steel_saw/blade_vertical_reversed");

    private SteelActorsClient() {}

    /** Client mod construction: loading this class creates the partials above. */
    public static void init() {}

    /** Block entity renderers (the saw's and harvester's always run; the drill's only without Flywheel). */
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(SteelActors.STEEL_DRILL_BE.get(), SteelDrillRenderer::new);
        event.registerBlockEntityRenderer(SteelActors.STEEL_SAW_BE.get(), SteelSawRenderer::new);
        event.registerBlockEntityRenderer(SteelActors.STEEL_HARVESTER_BE.get(), SteelHarvesterRenderer::new);
    }

    /** Flywheel visuals: the drill's rotating head, and the saw's rotating shaft (its blade is the renderer's). */
    public static void registerVisuals(FMLClientSetupEvent event) {
        SimpleBlockEntityVisualizer.builder(SteelActors.STEEL_DRILL_BE.get())
            .factory(OrientedRotatingVisual.of(DRILL_HEAD))
            .skipVanillaRender(be -> true)
            .apply();
        SimpleBlockEntityVisualizer.builder(SteelActors.STEEL_SAW_BE.get())
            .factory(SawVisual::new)
            .skipVanillaRender(be -> false)
            .apply();
    }

    // Called by the movement behaviours.

    public static void renderDrillInContraption(MovementContext context, VirtualRenderWorld renderWorld,
        ContraptionMatrices matrices, MultiBufferSource buffer) {
        SteelDrillRenderer.renderInContraption(context, renderWorld, matrices, buffer);
    }

    public static void renderSawInContraption(MovementContext context, VirtualRenderWorld renderWorld,
        ContraptionMatrices matrices, MultiBufferSource buffer) {
        SteelSawRenderer.renderInContraption(context, renderWorld, matrices, buffer);
    }

    public static void renderHarvesterInContraption(MovementContext context, VirtualRenderWorld renderWorld,
        ContraptionMatrices matrices, MultiBufferSource buffer) {
        SteelHarvesterRenderer.renderInContraption(context, renderWorld, matrices, buffer);
    }

    public static ActorVisual drillVisual(VisualizationContext visualizationContext, VirtualRenderWorld world,
        MovementContext context) {
        return new SteelDrillActorVisual(visualizationContext, world, context);
    }

    public static ActorVisual harvesterVisual(VisualizationContext visualizationContext, VirtualRenderWorld world,
        MovementContext context) {
        return new SteelHarvesterActorVisual(visualizationContext, world, context);
    }
}
