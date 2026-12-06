package com.more_recipes.even_more_recipes.frontier.galvanizing.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.more_recipes.even_more_recipes.frontier.galvanizing.GalvanizingVatBlockEntity;
import com.more_recipes.even_more_recipes.frontier.galvanizing.GalvanizingVats;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;

import net.createmod.catnip.platform.NeoForgeCatnipServices;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * The Galvanizing Vat's contents: the molten zinc bath, drawn at full brightness so it glows in molten zinc's tint, and
 * the parts being dipped, which sink into the bath, stay under it and rise out again over the cycle. Nothing here is
 * kinetic, so there is no Flywheel visual.
 */
public final class GalvanizingVatClient {

    private GalvanizingVatClient() {}

    /** From {@code FrontierClient.init}. */
    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(GalvanizingVatClient::registerRenderers);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(GalvanizingVats.VAT_BE.get(), VatRenderer::new);
    }

    public static class VatRenderer extends SafeBlockEntityRenderer<GalvanizingVatBlockEntity> {

        /** The cavity runs from y = 5/16 (floor) up to under the rim, and 2/16 to 14/16 on x and z. */
        private static final float FLOOR = 5 / 16f;
        private static final float TOP = 13 / 16f;
        private static final float WALL = 2 / 16f + 1 / 256f;

        public VatRenderer(BlockEntityRendererProvider.Context context) {}

        @Override
        protected void renderSafe(GalvanizingVatBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer,
                                  int light, int overlay) {
            FluidStack fluid = be.tank.getFluid();
            float surface = FLOOR;
            if (!fluid.isEmpty()) {
                float level = Mth.clamp(be.fluidLevel.getValue(partialTicks), 0, 1);
                // A thin puddle is always visible while there is something in the bath.
                float height = Math.max(1 / 32f, level * (TOP - FLOOR));
                surface = FLOOR + height;
                NeoForgeCatnipServices.FLUID_RENDERER.renderFluidBox(fluid, WALL, FLOOR, WALL, 1 - WALL, surface, 1 - WALL,
                    buffer, ms, LightTexture.FULL_BRIGHT, false, true);
            }
            ItemStack dipping = be.dipping();
            if (!dipping.isEmpty())
                renderDipping(be, dipping, surface, partialTicks, ms, buffer, light);
        }

        /** The dipped parts: down into the bath over the first fifth of the cycle, held, then back up over the last fifth. */
        private static void renderDipping(GalvanizingVatBlockEntity be, ItemStack stack, float surface, float partialTicks,
                                          PoseStack ms, MultiBufferSource buffer, int light) {
            float t = be.dipProgress();
            if (be.state() == GalvanizingVatBlockEntity.State.DIPPING)
                t = Mth.clamp(t + partialTicks / Math.max(1, be.dipTime()), 0, 1);
            float depth = t < 0.2f ? t / 0.2f : t > 0.8f ? (1 - t) / 0.2f : 1;
            depth = depth * depth * (3 - 2 * depth);
            float rest = surface + 3 / 16f;
            float low = FLOOR + 1.5f / 16f;
            float y = Mth.lerp(depth, rest, Math.min(low, surface - 1 / 16f));
            int shown = Math.min(stack.getCount(), 5);
            var renderer = Minecraft.getInstance().getItemRenderer();
            for (int i = 0; i < shown; i++) {
                ms.pushPose();
                ms.translate(0.5 + (i % 2 == 0 ? -1 : 1) * 0.12 * (i > 0 ? 1 : 0), y + i * 0.015, 0.5 + (i == 3 || i == 4 ? 0.12 : -0.05 * (i > 0 ? 1 : 0)));
                ms.mulPose(Axis.XP.rotationDegrees(90));
                ms.mulPose(Axis.ZP.rotationDegrees(i * 37 + 12));
                ms.scale(0.5f, 0.5f, 0.5f);
                renderer.renderStatic(stack, ItemDisplayContext.FIXED, depth > 0.5f ? LightTexture.FULL_BRIGHT : light,
                    OverlayTexture.NO_OVERLAY, ms, buffer, be.getLevel(), i);
                ms.popPose();
            }
        }
    }
}
