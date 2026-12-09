package com.more_recipes.even_more_recipes.fluids.dip.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.more_recipes.even_more_recipes.fluids.dip.DipRowBlockEntity;
import com.more_recipes.even_more_recipes.fluids.dip.DipTankBlockEntity;
import com.more_recipes.even_more_recipes.fluids.dip.DipTiers;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;

import net.createmod.catnip.platform.NeoForgeCatnipServices;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.fluids.FluidStack;

/** The Parallel / Routed Dip Tanks' contents: the shared bath in every tub, and each tub's own sinking item. */
public final class DipRowClient {

    private DipRowClient() {}

    /** From {@code FluidExpansionClient.init}. */
    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(DipRowClient::registerRenderers);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        for (var type : DipTiers.types())
            event.registerBlockEntityRenderer(type, RowRenderer::new);
    }

    public static class RowRenderer extends SafeBlockEntityRenderer<DipRowBlockEntity> {

        private static final float FLOOR = 5 / 16f;
        private static final float TOP = 13 / 16f;
        private static final float WALL = 2 / 16f + 1 / 256f;

        public RowRenderer(BlockEntityRendererProvider.Context context) {}

        @Override
        protected void renderSafe(DipRowBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer,
                                  int light, int overlay) {
            DipRowBlockEntity holder = be.tankHolder();
            float surface = FLOOR;
            FluidStack fluid = holder.tank().getFluid();
            if (!fluid.isEmpty()) {
                float level = Mth.clamp(holder.fluidLevel.getValue(partialTicks), 0, 1);
                float height = Math.max(1 / 32f, level * (TOP - FLOOR));
                surface = FLOOR + height;
                NeoForgeCatnipServices.FLUID_RENDERER.renderFluidBox(fluid, WALL, FLOOR, WALL, 1 - WALL, surface, 1 - WALL,
                    buffer, ms, light, false, true);
            }
            ItemStack dipping = be.dipping();
            if (dipping.isEmpty())
                return;
            float t = be.dipProgress();
            if (be.state() == DipTankBlockEntity.State.DIPPING)
                t = Mth.clamp(t + partialTicks / Math.max(1, be.dipTime()), 0, 1);
            float depth = t < 0.2f ? t / 0.2f : t > 0.8f ? (1 - t) / 0.2f : 1;
            depth = depth * depth * (3 - 2 * depth);
            float rest = surface + 3 / 16f;
            float low = FLOOR + 1.5f / 16f;
            float y = Mth.lerp(depth, rest, Math.min(low, surface - 1 / 16f));
            ms.pushPose();
            ms.translate(0.5, y, 0.5);
            ms.mulPose(Axis.XP.rotationDegrees(90));
            ms.mulPose(Axis.ZP.rotationDegrees(12));
            ms.scale(0.5f, 0.5f, 0.5f);
            Minecraft.getInstance().getItemRenderer().renderStatic(dipping, ItemDisplayContext.FIXED, light,
                OverlayTexture.NO_OVERLAY, ms, buffer, be.getLevel(), 0);
            ms.popPose();
        }
    }
}
