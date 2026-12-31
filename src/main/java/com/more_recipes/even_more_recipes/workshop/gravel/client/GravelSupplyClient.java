package com.more_recipes.even_more_recipes.workshop.gravel.client;

import com.more_recipes.even_more_recipes.workshop.client.SpinningPartRenderer;
import com.more_recipes.even_more_recipes.workshop.gravel.GravelSupply;
import com.more_recipes.even_more_recipes.workshop.gravel.RockBreakerBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringRenderer;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** The Rock Breaker's spinning jaw drum and its filter item. */
public final class GravelSupplyClient {

    public static final PartialModel DRUM = SpinningPartRenderer.partial("rock_breaker/drum");

    private GravelSupplyClient() {}

    /** Must run during client mod construction, before models load. */
    public static void init() {}

    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(GravelSupply.BREAKER.type().get(), Breaker::new);
    }

    /** The vanilla renderer stays on, for the filter item. */
    public static void registerVisuals() {
        SimpleBlockEntityVisualizer.builder(GravelSupply.BREAKER.type().get())
            .factory(SingleAxisRotatingVisual.of(DRUM))
            .skipVanillaRender(be -> false)
            .apply();
    }

    private static final class Breaker extends SpinningPartRenderer<RockBreakerBlockEntity> {
        Breaker(BlockEntityRendererProvider.Context context) {
            super(context, DRUM);
        }

        @Override
        protected void renderSafe(RockBreakerBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer,
                                  int light, int overlay) {
            super.renderSafe(be, partialTicks, ms, buffer, light, overlay);
            FilteringRenderer.renderOnBlockEntity(be, partialTicks, ms, buffer, light, overlay);
        }
    }
}
