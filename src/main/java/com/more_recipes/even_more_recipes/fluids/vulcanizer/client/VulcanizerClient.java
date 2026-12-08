package com.more_recipes.even_more_recipes.fluids.vulcanizer.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.more_recipes.even_more_recipes.fluids.vulcanizer.VulcanizerBlockEntity;
import com.more_recipes.even_more_recipes.fluids.vulcanizer.Vulcanizers;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;

import net.createmod.catnip.platform.NeoForgeCatnipServices;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.Mth;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.fluids.FluidStack;

/** The Vulcanizer's contents: the latex in the vessel, drawn as a pool. */
public final class VulcanizerClient {

    private VulcanizerClient() {}

    /** From {@code FluidExpansionClient.init}. */
    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(VulcanizerClient::registerRenderers);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(Vulcanizers.VULCANIZER.type().get(), VulcanizerRenderer::new);
    }

    public static class VulcanizerRenderer extends SafeBlockEntityRenderer<VulcanizerBlockEntity> {

        private static final float FLOOR = 4 / 16f;
        private static final float TOP = 12 / 16f;
        private static final float WALL = 3 / 16f + 1 / 256f;

        public VulcanizerRenderer(BlockEntityRendererProvider.Context context) {}

        @Override
        protected void renderSafe(VulcanizerBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer,
                                  int light, int overlay) {
            FluidStack fluid = be.input.getFluid();
            if (fluid.isEmpty())
                return;
            float level = Mth.clamp(be.fluidLevel.getValue(partialTicks), 0, 1);
            float height = Math.max(1 / 32f, level * (TOP - FLOOR));
            NeoForgeCatnipServices.FLUID_RENDERER.renderFluidBox(fluid, WALL, FLOOR, WALL, 1 - WALL, FLOOR + height, 1 - WALL,
                buffer, ms, light, false, true);
        }
    }
}
