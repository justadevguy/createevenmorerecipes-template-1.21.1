package com.more_recipes.even_more_recipes.millworks.instruments.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.more_recipes.even_more_recipes.millworks.instruments.WeatherVaneBlockEntity;

import net.createmod.catnip.render.CachedBuffers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.Mth;

/** The Weather Vane's rooster, turning about the rod. The angle is accumulated by the block entity (rain and thunder only). */
public class WeatherVaneRenderer implements BlockEntityRenderer<WeatherVaneBlockEntity> {

    public WeatherVaneRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(WeatherVaneBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
        float prev = be.prevAngle;
        float now = be.angle;
        if (now < prev)
            now += 360;
        CachedBuffers.partial(MillInstrumentsClient.VANE, be.getBlockState())
            .center().rotateYDegrees(Mth.lerp(partialTicks, prev, now)).uncenter()
            .light(light)
            .renderInto(ms, buffer.getBuffer(RenderType.cutout()));
    }
}
