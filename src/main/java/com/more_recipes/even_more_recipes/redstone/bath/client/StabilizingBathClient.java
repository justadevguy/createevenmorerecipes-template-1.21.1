package com.more_recipes.even_more_recipes.redstone.bath.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.more_recipes.even_more_recipes.redstone.bath.BathTiers;
import com.more_recipes.even_more_recipes.redstone.bath.StabilizingBathBlockEntity;
import com.more_recipes.even_more_recipes.redstone.bath.StabilizingBaths;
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

/** The Stabilizing Bath's contents: the three fluids stacked in the tub, and the part sinking in and rising out. */
public final class StabilizingBathClient {

    private StabilizingBathClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(StabilizingBathClient::registerRenderers);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(StabilizingBaths.BATH_BE.get(), BathRenderer::new);
        for (var type : BathTiers.types())
            event.registerBlockEntityRenderer(type, BathRenderer::new);
        event.registerBlockEntityRenderer(com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines3.STABILIZING_BATH.type().get(), BathRenderer::new);
    }

    public static class BathRenderer extends SafeBlockEntityRenderer<StabilizingBathBlockEntity> {

        private static final float FLOOR = 5 / 16f;
        private static final float TOP = 13 / 16f;
        private static final float WALL = 2 / 16f + 1 / 256f;
        /** Draw order, bottom to top: Spent output, then the two input tanks. */
        private static final int[] ORDER = {StabilizingBathBlockEntity.OUT_TANK, 0, 1};

        public BathRenderer(BlockEntityRendererProvider.Context context) {}

        @Override
        protected void renderSafe(StabilizingBathBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer,
                                  int light, int overlay) {
            // A lane of a Parallel / Routed row shows its master's (shared) fluids.
            StabilizingBathBlockEntity holder = be.tankHolder();
            float surface = FLOOR;
            for (int index : ORDER) {
                FluidStack fluid = holder.tanks[index].getFluid();
                if (fluid.isEmpty())
                    continue;
                float level = Mth.clamp(holder.levels[index].getValue(partialTicks), 0, 1);
                float height = Math.max(1 / 32f, level * (TOP - FLOOR) / 3f);
                float next = surface + height;
                NeoForgeCatnipServices.FLUID_RENDERER.renderFluidBox(fluid, WALL, surface, WALL, 1 - WALL, next, 1 - WALL,
                    buffer, ms, light, false, true);
                surface = next;
            }
            ItemStack dipping = be.dipping();
            if (!dipping.isEmpty())
                renderDipping(be, dipping, surface, partialTicks, ms, buffer, light);
        }

        private static void renderDipping(StabilizingBathBlockEntity be, ItemStack stack, float surface, float partialTicks,
                                          PoseStack ms, MultiBufferSource buffer, int light) {
            float t = be.dipProgress();
            if (be.state() == StabilizingBathBlockEntity.State.STABILIZING)
                t = Mth.clamp(t + partialTicks / Math.max(1, be.dipTime()), 0, 1);
            float depth = t < 0.2f ? t / 0.2f : t > 0.8f ? (1 - t) / 0.2f : 1;
            depth = depth * depth * (3 - 2 * depth);
            float rest = surface + 3 / 16f;
            float low = FLOOR + 1.5f / 16f;
            float y = Mth.lerp(depth, rest, Math.min(low, surface - 1 / 16f));
            var renderer = Minecraft.getInstance().getItemRenderer();
            ms.pushPose();
            ms.translate(0.5, y, 0.5);
            ms.mulPose(Axis.XP.rotationDegrees(90));
            ms.mulPose(Axis.ZP.rotationDegrees(12));
            ms.scale(0.5f, 0.5f, 0.5f);
            renderer.renderStatic(stack, ItemDisplayContext.FIXED, light, OverlayTexture.NO_OVERLAY, ms, buffer,
                be.getLevel(), 0);
            ms.popPose();
        }
    }
}
