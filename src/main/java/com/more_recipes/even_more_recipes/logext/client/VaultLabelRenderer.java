package com.more_recipes.even_more_recipes.logext.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.more_recipes.even_more_recipes.logext.LogExtBlock;
import com.more_recipes.even_more_recipes.logext.LogExtBlockEntity;
import com.more_recipes.even_more_recipes.logext.vault.VaultLabelBlockEntity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;

/**
 * Draws the Vault Label's item and count on the outer face of its plate. The plate model has its host to the north (-Z), so the
 * block is turned like the blockstate turns the model and the picture then sits on the +Z side, 3 px in from the back
 * (the same frame as the Picking Display's renderer: text reads left to right with a flipped Y scale, items are turned 180 degrees).
 */
public class VaultLabelRenderer implements BlockEntityRenderer<LogExtBlockEntity> {

    /** The plate is 3 px deep with its host side at -0.5: the front face is here, plus a hair. */
    private static final float FRONT = -0.5f + 3f / 16f + 0.004f;
    private static final float TEXT_SCALE = 0.016f;

    public VaultLabelRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(LogExtBlockEntity be, float partialTick, PoseStack ps, MultiBufferSource buffer, int light, int overlay) {
        if (!(be instanceof VaultLabelBlockEntity label) || label.shown().isEmpty() || be.getLevel() == null)
            return;
        Direction host = be.getBlockState().getValue(LogExtBlock.FACING);
        ps.pushPose();
        ps.translate(0.5, 0.5, 0.5);
        // The blockstate turns a model whose host is to the north towards the real host.
        switch (host) {
            case UP -> ps.mulPose(Axis.XP.rotationDegrees(90));
            case DOWN -> ps.mulPose(Axis.XP.rotationDegrees(-90));
            default -> ps.mulPose(Axis.YP.rotationDegrees(180 - host.toYRot()));
        }
        ps.translate(0, 0, FRONT);

        ps.pushPose();
        ps.translate(0, 0.1, 0);
        ps.mulPose(Axis.YP.rotationDegrees(180));
        ps.scale(0.5f, 0.5f, 0.02f);
        Minecraft.getInstance().getItemRenderer().renderStatic(label.shown(), ItemDisplayContext.FIXED, light,
            OverlayTexture.NO_OVERLAY, ps, buffer, be.getLevel(), (int) be.getBlockPos().asLong());
        ps.popPose();

        String text = VaultLabelBlockEntity.compact(label.count());
        Font font = Minecraft.getInstance().font;
        ps.pushPose();
        ps.translate(0, -0.3, 0);
        ps.scale(TEXT_SCALE, -TEXT_SCALE, TEXT_SCALE);
        font.drawInBatch(text, -font.width(text) / 2f, 0, 0xFFFFFF, true, ps.last().pose(), buffer,
            Font.DisplayMode.NORMAL, 0, light);
        ps.popPose();
        ps.popPose();
    }
}
