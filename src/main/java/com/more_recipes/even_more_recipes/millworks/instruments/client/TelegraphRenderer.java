package com.more_recipes.even_more_recipes.millworks.instruments.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.more_recipes.even_more_recipes.millworks.instruments.EngineOrderTelegraphBlock;
import com.more_recipes.even_more_recipes.millworks.instruments.EngineOrderTelegraphBlockEntity;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.Mth;

/** The Engine Order Telegraph's lever, swinging {@code ANGLE_STEP} degrees per dial position about its pivot on the dial. */
public class TelegraphRenderer implements BlockEntityRenderer<EngineOrderTelegraphBlockEntity> {

    /** Pivot of the lever on the front face, in pixels. */
    public static final float PIVOT_X = 8, PIVOT_Y = 9.5f;

    public TelegraphRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(EngineOrderTelegraphBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer, int light,
                       int overlay) {
        var state = be.getBlockState();
        PartDraw.front(ms, buffer, MillInstrumentsClient.TELEGRAPH_LEVER, state, light, state.getValue(EngineOrderTelegraphBlock.FACING),
            PIVOT_X, PIVOT_Y, Mth.lerp(partialTicks, be.prevAngle, be.angle));
    }
}
