package com.more_recipes.even_more_recipes.frontier.lathe.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.more_recipes.even_more_recipes.frontier.lathe.LatheBlockEntity;
import com.more_recipes.even_more_recipes.frontier.lathe.Lathes;
import com.more_recipes.even_more_recipes.workshop.client.SpinningPartRenderer;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringRenderer;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * The Brass Lathe's chuck (spindle, chuck jaws and the wood blank): a partial spinning with the shaft below, and its
 * recipe filter on the west side of the bed (drawn with Flywheel on or off).
 */
public final class LatheClient {

    public static final PartialModel CHUCK = SpinningPartRenderer.partial("brass_lathe/chuck");

    private LatheClient() {}

    /** Must run during client mod construction, before models load; binds its own renderer and visual listeners. */
    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(LatheClient::registerRenderers);
        modEventBus.addListener(LatheClient::registerVisuals);
    }

    /** Moving part when Flywheel is off. */
    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(Lathes.LATHE.type().get(), context -> new Renderer(context));
    }

    /** Moving part when Flywheel is on. */
    private static void registerVisuals(FMLClientSetupEvent event) {
        // Create's kinetic renderer stops drawing with Flywheel on, but the filter still needs the renderer.
        SimpleBlockEntityVisualizer.builder(Lathes.LATHE.type().get())
            .factory(SingleAxisRotatingVisual.of(CHUCK))
            .skipVanillaRender(be -> false)
            .apply();
    }

    /** The spinning chuck plus the filter item on the bed's front. */
    private static class Renderer extends SpinningPartRenderer<LatheBlockEntity> {

        Renderer(BlockEntityRendererProvider.Context context) {
            super(context, CHUCK);
        }

        @Override
        protected void renderSafe(LatheBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer,
                                  int light, int overlay) {
            FilteringRenderer.renderOnBlockEntity(be, partialTicks, ms, buffer, light, overlay);
            super.renderSafe(be, partialTicks, ms, buffer, light, overlay);
        }
    }
}
