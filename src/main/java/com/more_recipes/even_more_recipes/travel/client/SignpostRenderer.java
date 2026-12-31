package com.more_recipes.even_more_recipes.travel.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.more_recipes.even_more_recipes.travel.station.SignpostBlockEntity;
import com.more_recipes.even_more_recipes.travel.station.WaypointSignpostBlock;

import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

/** Writes the post's name on both sides of its board. */
public class SignpostRenderer implements BlockEntityRenderer<SignpostBlockEntity> {

    private final Font font;

    public SignpostRenderer(BlockEntityRendererProvider.Context context) {
        font = context.getFont();
    }

    @Override
    public void render(SignpostBlockEntity post, float partialTick, PoseStack pose, MultiBufferSource buffers, int light,
                       int overlay) {
        String name = post.text();
        if (name.isEmpty())
            return;
        float scale = Math.min(1 / 70f, 0.8f / font.width(name));
        float yaw = post.getBlockState().getValue(WaypointSignpostBlock.FACING).toYRot();
        for (int side = 0; side < 2; side++) {
            pose.pushPose();
            pose.translate(0.5, 0.75, 0.5);
            pose.mulPose(Axis.YP.rotationDegrees(-yaw + side * 180));
            pose.translate(0, 0, 1.05 / 16);
            pose.scale(scale, -scale, scale);
            font.drawInBatch(name, -font.width(name) / 2f, -4, 0xFF2A2018, false, pose.last().pose(), buffers,
                Font.DisplayMode.POLYGON_OFFSET, 0, light);
            pose.popPose();
        }
    }
}
