package com.more_recipes.even_more_recipes.industry.crucible.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.more_recipes.even_more_recipes.industry.crucible.CrucibleBlockEntity;
import com.more_recipes.even_more_recipes.industry.crucible.Crucibles;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;

import net.createmod.catnip.platform.NeoForgeCatnipServices;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.Mth;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/** The Crucible's contents: the fluid it holds, drawn as a pool in the open vessel. Nothing here is kinetic. */
public final class CrucibleClient {

    private CrucibleClient() {}

    /** From {@code IndustryClient.init}. */
    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(CrucibleClient::registerRenderers);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(Crucibles.CRUCIBLE_BE.get(), CrucibleRenderer::new);
        event.registerBlockEntityRenderer(Crucibles.COMPRESSED_CRUCIBLE_BE.get(), CrucibleRenderer::new);
    }

    public static class CrucibleRenderer extends SafeBlockEntityRenderer<CrucibleBlockEntity> {

        /** The cavity runs from y = 5/16 (floor) up to under the rim at 13/16, and 3/16 to 13/16 on x and z. */
        private static final float FLOOR = 5 / 16f;
        private static final float TOP = 12 / 16f;
        private static final float WALL = 3 / 16f + 1 / 256f;

        public CrucibleRenderer(BlockEntityRendererProvider.Context context) {}

        @Override
        protected void renderSafe(CrucibleBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer,
                                  int light, int overlay) {
            FluidTank tank = be.shownTank();
            FluidStack fluid = tank.getFluid();
            if (fluid.isEmpty())
                return;
            float level = Mth.clamp(be.fluidLevel.getValue(partialTicks), 0, 1);
            // A thin puddle is always visible while there is something in the tank.
            float height = Math.max(1 / 32f, level * (TOP - FLOOR));
            boolean gas = fluid.getFluid().getFluidType().isLighterThanAir();
            float yMin = gas ? TOP - height : FLOOR;
            float yMax = gas ? TOP : FLOOR + height;
            NeoForgeCatnipServices.FLUID_RENDERER.renderFluidBox(fluid, WALL, yMin, WALL, 1 - WALL, yMax, 1 - WALL,
                buffer, ms, light, false, true);
        }
    }
}
