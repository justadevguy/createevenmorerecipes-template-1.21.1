package com.more_recipes.even_more_recipes.indlog.floor.client;

import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.more_recipes.even_more_recipes.indlog.floor.PickingDisplayBlockEntity;
import com.more_recipes.even_more_recipes.indlog.floor.PickingDisplayBlockEntity.Line;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemDisplayContext;

/**
 * Draws the Order Slip lines on the front of a Picking Display: an item icon, "have / want" in text (red nothing, yellow
 * partly, green picked), the address on top and a "+n more" row when the slip has more lines than fit.
 */
public class PickingDisplayRenderer implements BlockEntityRenderer<PickingDisplayBlockEntity> {

    /** The front face sits 3 px in from the back; draw just in front of it. */
    private static final float FRONT = -0.5f + 3f / 16f + 0.004f;
    private static final float TEXT_SCALE = 0.011f;
    private static final float ROW = 0.15f;

    public PickingDisplayRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(PickingDisplayBlockEntity be, float partialTick, PoseStack ps, MultiBufferSource buffer, int light, int overlay) {
        List<Line> lines = be.lines();
        if (lines.isEmpty() || be.getLevel() == null)
            return;
        Minecraft mc = Minecraft.getInstance();
        Font font = mc.font;
        ps.pushPose();
        ps.translate(0.5, 0.5, 0.5);
        ps.mulPose(Axis.YP.rotationDegrees(-be.facing().toYRot()));
        ps.translate(0, 0, FRONT);

        // Header: the address.
        String address = be.address();
        if (!address.isBlank())
            text(font, ps, buffer, light, address, -0.44f, 0.4f, 0xFFD27F, 0.9f);
        int shown = Math.min(lines.size(), PickingDisplayBlockEntity.MAX_LINES);
        boolean more = lines.size() > shown;
        if (more)
            shown--;
        for (int i = 0; i < shown; i++) {
            Line line = lines.get(i);
            float y = 0.27f - i * ROW;
            ps.pushPose();
            ps.translate(-0.34f, y, 0);
            ps.mulPose(Axis.YP.rotationDegrees(180));
            ps.scale(0.26f, 0.26f, 0.01f);
            mc.getItemRenderer().renderStatic(line.stack(), ItemDisplayContext.FIXED, light, OverlayTexture.NO_OVERLAY, ps, buffer,
                be.getLevel(), (int) be.getBlockPos().asLong() + i);
            ps.popPose();
            int colour = line.done() ? 0x55FF55 : line.have() > 0 ? 0xFFD55A : 0xFF7070;
            text(font, ps, buffer, light, line.have() + "/" + line.want(), -0.2f, y + 0.045f, colour, 1f);
        }
        if (more)
            text(font, ps, buffer, light, Component.translatable("createevenmorerecipes.picking_display.more",
                lines.size() - shown).getString(), -0.44f, 0.27f - shown * ROW + 0.045f, 0xAAAAAA, 1f);
        ps.popPose();
    }

    /** Draws a string with its top-left corner at (x, y) on the panel plane. */
    private static void text(Font font, PoseStack ps, MultiBufferSource buffer, int light, String s, float x, float y, int colour,
                             float scale) {
        ps.pushPose();
        ps.translate(x, y, 0);
        float f = TEXT_SCALE * scale;
        ps.scale(f, -f, f);
        font.drawInBatch(s, 0, 0, colour, false, ps.last().pose(), buffer, Font.DisplayMode.NORMAL, 0, light);
        ps.popPose();
    }
}
