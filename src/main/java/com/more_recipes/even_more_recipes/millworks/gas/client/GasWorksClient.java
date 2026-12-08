package com.more_recipes.even_more_recipes.millworks.gas.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.millworks.gas.GasWorks;
import com.more_recipes.even_more_recipes.millworks.gas.GasometerBlockEntity;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.createmod.catnip.render.CachedBuffers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * Client side of the Gas stage: the Gasometer's bell, a one block tall drum (partial {@code gasometer/bell}) that rises
 * inside the frame as the column fills. A plain block entity renderer (nothing kinetic, no Flywheel visual needed).
 */
public final class GasWorksClient {

    public static final PartialModel BELL = PartialModel.of(
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "block/gasometer/bell"));

    private GasWorksClient() {}

    /** From {@code MillworksClient.init}: loading the class creates the partial; the renderer is registered. */
    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(GasWorksClient::registerRenderers);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(GasWorks.GASOMETER_BE.get(), BellRenderer::new);
    }

    public static class BellRenderer extends SafeBlockEntityRenderer<GasometerBlockEntity> {

        public BellRenderer(BlockEntityRendererProvider.Context context) {}

        @Override
        protected void renderSafe(GasometerBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer,
                                  int light, int overlay) {
            if (!be.isController())
                return;
            float fill = Mth.lerp(partialTicks, be.lastRenderFill, be.renderFill);
            // The bell is 12/16 tall and rides between the floor plate and the roof plate.
            float travel = Math.max(0, be.getHeight() - 14f / 16f - 2f / 16f);
            CachedBuffers.partial(BELL, be.getBlockState())
                .translate(0, 1f / 16f + travel * fill, 0)
                .light(light)
                .renderInto(ms, buffer.getBuffer(RenderType.cutout()));
        }

        @Override
        public boolean shouldRenderOffScreen(GasometerBlockEntity be) {
            return be.getHeight() > 1;
        }
    }
}
