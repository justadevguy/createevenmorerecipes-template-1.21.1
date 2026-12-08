package com.more_recipes.even_more_recipes.fluids.settling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.more_recipes.even_more_recipes.fluids.settling.Settling;
import com.more_recipes.even_more_recipes.fluids.settling.SettlingTankBlockEntity;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;

import net.createmod.catnip.platform.NeoForgeCatnipServices;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/** The Settling Tank's contents: the layers (first output at the bottom, then the input, then the second output). */
public final class SettlingTankClient {

    private SettlingTankClient() {}

    /** From {@code FluidExpansionClient.init}. */
    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(SettlingTankClient::registerRenderers);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(Settling.TANK.type().get(), SettlingRenderer::new);
    }

    public static class SettlingRenderer extends SafeBlockEntityRenderer<SettlingTankBlockEntity> {

        private static final float FLOOR = 2 / 16f;
        private static final float TOP = 14 / 16f;
        private static final float WALL = 2 / 16f + 1 / 256f;

        public SettlingRenderer(BlockEntityRendererProvider.Context context) {}

        @Override
        protected void renderSafe(SettlingTankBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer,
                                  int light, int overlay) {
            FluidTank[] layers = {be.outputA, be.input, be.outputB};
            float total = 0;
            for (FluidTank tank : layers)
                total += tank.getFluidAmount();
            if (total <= 0)
                return;
            // One full block is the input tank's capacity; more than that is squeezed in.
            float scale = Math.max(be.input.getCapacity(), total);
            float surface = FLOOR;
            for (FluidTank tank : layers) {
                FluidStack fluid = tank.getFluid();
                if (fluid.isEmpty())
                    continue;
                float height = Math.max(1 / 32f, tank.getFluidAmount() / scale * (TOP - FLOOR));
                float next = Math.min(TOP, surface + height);
                NeoForgeCatnipServices.FLUID_RENDERER.renderFluidBox(fluid, WALL, surface, WALL, 1 - WALL, next, 1 - WALL,
                    buffer, ms, light, false, true);
                surface = next;
            }
        }
    }
}
