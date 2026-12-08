package com.more_recipes.even_more_recipes.millworks.instruments.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.more_recipes.even_more_recipes.millworks.instruments.BarometerBlock;
import com.more_recipes.even_more_recipes.millworks.instruments.BarometerBlockEntity;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.Mth;

/** The Barometer's needle: 0 at 135 degrees left of up, 15 at 135 degrees right, like the Pyrometer's dial. */
public class BarometerRenderer implements BlockEntityRenderer<BarometerBlockEntity> {

    public BarometerRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(BarometerBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
        var state = be.getBlockState();
        float value = Mth.lerp(partialTicks, be.prevNeedle, be.needle);
        PartDraw.front(ms, buffer, MillInstrumentsClient.NEEDLE, state, light, state.getValue(BarometerBlock.FACING), 8, 8,
            -135f + value * 18f);
    }
}
