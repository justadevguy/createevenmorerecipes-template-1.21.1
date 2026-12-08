package com.more_recipes.even_more_recipes.fluids.glass.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.more_recipes.even_more_recipes.fluids.glass.GlassTankFurnaceBlockEntity;
import com.more_recipes.even_more_recipes.fluids.glass.GlassTankFurnaces;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;

import net.createmod.catnip.platform.NeoForgeCatnipServices;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.Mth;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.fluids.FluidStack;

/** The Glass Tank Furnace's Molten Glass, drawn as a pool in the open tank. */
public final class GlassFurnaceClient {

    private GlassFurnaceClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(GlassFurnaceClient::registerRenderers);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(GlassTankFurnaces.FURNACE_BE.get(), PoolRenderer::new);
    }

    public static class PoolRenderer extends SafeBlockEntityRenderer<GlassTankFurnaceBlockEntity> {

        /** The cavity runs from y = 4/16 up to 13/16 and 2/16 to 14/16 on x and z (see tools/fluids/gen_cast_iron_b.py). */
        private static final float FLOOR = 4 / 16f;
        private static final float TOP = 13 / 16f;
        private static final float WALL = 2 / 16f + 1 / 256f;

        public PoolRenderer(BlockEntityRendererProvider.Context context) {}

        @Override
        protected void renderSafe(GlassTankFurnaceBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer,
                                  int light, int overlay) {
            FluidStack fluid = be.tank.getFluid();
            if (fluid.isEmpty())
                return;
            float level = Mth.clamp(be.fluidLevel.getValue(partialTicks), 0, 1);
            float height = Math.max(1 / 32f, level * (TOP - FLOOR));
            NeoForgeCatnipServices.FLUID_RENDERER.renderFluidBox(fluid, WALL, FLOOR, WALL, 1 - WALL, FLOOR + height, 1 - WALL,
                buffer, ms, light, false, true);
        }
    }
}
