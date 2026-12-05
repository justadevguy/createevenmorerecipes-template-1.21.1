package com.more_recipes.even_more_recipes.kinetic.movers.client;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.kinetic.movers.SteelMovers;
import com.more_recipes.even_more_recipes.kinetic.movers.SteelRopePulleyBlockEntity;
import com.simibubi.create.content.contraptions.piston.MechanicalPistonRenderer;
import com.simibubi.create.content.contraptions.pulley.PulleyRenderer;
import com.simibubi.create.content.contraptions.pulley.RopePulleyVisual;
import com.simibubi.create.content.kinetics.base.ShaftVisual;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * Client side of the steel movers; each hook is called from KineticClient. The piston and pulley use Create's own
 * renderers and visuals (their moving parts are Create's poles, rope and magnet); the gantry carriage has a copy with
 * the steel pinion.
 */
public final class SteelMoversClient {

    /** The Steel Gantry Carriage's pinion (Create's {@code gantry_carriage/wheels} with a steel cogwheel texture). */
    public static final PartialModel STEEL_GANTRY_COGS = PartialModel.of(
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "block/steel_gantry_carriage/wheels"));

    private SteelMoversClient() {}

    /** Client mod construction: the partial above exists before models load (loading this class creates it). */
    public static void init() {}

    /** Fallback rendering, used when Flywheel instancing is turned off. */
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(SteelMovers.STEEL_MECHANICAL_PISTON_BE.get(), MechanicalPistonRenderer::new);
        event.registerBlockEntityRenderer(SteelMovers.STEEL_ROPE_PULLEY_BE.get(), SteelPulleyRenderer::new);
        event.registerBlockEntityRenderer(SteelMovers.STEEL_GANTRY_CARRIAGE_BE.get(), SteelGantryCarriageRenderer::new);
    }

    /** Flywheel visuals. */
    public static void registerVisuals() {
        SimpleBlockEntityVisualizer.builder(SteelMovers.STEEL_MECHANICAL_PISTON_BE.get())
            .factory(ShaftVisual::new)
            .skipVanillaRender(be -> true)
            .apply();
        SimpleBlockEntityVisualizer.builder(SteelMovers.STEEL_ROPE_PULLEY_BE.get())
            .factory(RopePulleyVisual::new)
            .skipVanillaRender(be -> true)
            .apply();
        SimpleBlockEntityVisualizer.builder(SteelMovers.STEEL_GANTRY_CARRIAGE_BE.get())
            .factory(SteelGantryCarriageVisual::new)
            .skipVanillaRender(be -> true)
            .apply();
    }

    /** Create's pulley renderer, drawn from twice as far away (the rope can be twice as long). */
    public static class SteelPulleyRenderer extends PulleyRenderer {

        public SteelPulleyRenderer(BlockEntityRendererProvider.Context context) {
            super(context);
        }

        @Override
        public int getViewDistance() {
            return SteelRopePulleyBlockEntity.maxRopeLength();
        }
    }
}
