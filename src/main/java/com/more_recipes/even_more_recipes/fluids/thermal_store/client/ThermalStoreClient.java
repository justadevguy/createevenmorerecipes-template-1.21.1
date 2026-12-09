package com.more_recipes.even_more_recipes.fluids.thermal_store.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.more_recipes.even_more_recipes.fluids.thermal_store.ThermalStoreBlockEntity;
import com.more_recipes.even_more_recipes.fluids.thermal_store.ThermalStores;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;

import net.createmod.catnip.platform.NeoForgeCatnipServices;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.Mth;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.fluids.FluidStack;

/** The Thermal Store's Molten Salt, drawn inside the frame over the whole column (renderer on the controller). */
public final class ThermalStoreClient {

    private ThermalStoreClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(ThermalStoreClient::registerRenderers);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ThermalStores.STORE_BE.get(), SaltRenderer::new);
    }

    public static class SaltRenderer extends SafeBlockEntityRenderer<ThermalStoreBlockEntity> {

        /** The open cell between the 2/16 corner posts and the 2/16 end plates (see tools/fluids/gen_cast_iron_b.py). */
        private static final float WALL = 2 / 16f + 1 / 256f;
        private static final float END = 2 / 16f;

        public SaltRenderer(BlockEntityRendererProvider.Context context) {}

        @Override
        protected void renderSafe(ThermalStoreBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer,
                                  int light, int overlay) {
            if (!be.isController())
                return;
            FluidStack fluid = be.fluid();
            if (fluid.isEmpty())
                return;
            float fill = Mth.clamp(Mth.lerp(partialTicks, be.lastRenderFill, be.renderFill), 0, 1);
            float room = be.getHeight() - 2 * END;
            float top = END + Math.max(1 / 32f, room * fill);
            NeoForgeCatnipServices.FLUID_RENDERER.renderFluidBox(fluid, WALL, END, WALL, 1 - WALL, top, 1 - WALL,
                buffer, ms, 0xF000F0, false, true);
        }

        @Override
        public boolean shouldRenderOffScreen(ThermalStoreBlockEntity be) {
            return be.getHeight() > 1;
        }
    }
}
