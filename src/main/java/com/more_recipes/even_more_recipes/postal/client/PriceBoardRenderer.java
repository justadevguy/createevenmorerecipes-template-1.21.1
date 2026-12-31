package com.more_recipes.even_more_recipes.postal.client;

import com.more_recipes.even_more_recipes.postal.shop.PriceBoardBlock;
import com.more_recipes.even_more_recipes.postal.shop.PriceBoardBlockEntity;
import com.more_recipes.even_more_recipes.postal.shop.ShopBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/**
 * Draws the trade of the shop behind a Price Board: the goods on the left, the price on the right (each with its count) and the
 * sales left below. Draws nothing without a shop or a trade; the shop is looked up once per frame (two block entity lookups).
 */
public class PriceBoardRenderer implements BlockEntityRenderer<PriceBoardBlockEntity> {

    private static final float ITEM_SCALE = 0.34F;
    private static final float TEXT_SCALE = 0.009F;

    public PriceBoardRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(PriceBoardBlockEntity board, float partialTick, PoseStack pose, MultiBufferSource buffer, int light, int overlay) {
        if (board.getLevel() == null)
            return;
        ShopBlockEntity shop = board.shop();
        if (shop == null || !shop.hasTrade())
            return;
        Direction facing = board.getBlockState().getValue(PriceBoardBlock.FACING);
        int lit = LevelRenderer.getLightColor(board.getLevel(), board.getBlockPos().relative(facing));
        // Frame: the front of the board looks along +z, +x is the viewer's right; the panel's front face is at z = -0.375.
        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(-facing.toYRot()));
        item(shop.goods(), -0.2F, 0.12F, pose, buffer, lit, board);
        item(shop.price(), 0.2F, 0.12F, pose, buffer, lit, board);
        Font font = Minecraft.getInstance().font;
        text(font, "x" + shop.goods().getCount(), -0.2F, -0.08F, 0xFFFFFF, pose, buffer, lit);
        text(font, "x" + shop.price().getCount(), 0.2F, -0.08F, 0xFFD94A, pose, buffer, lit);
        text(font, "\u2192", 0.0F, 0.1F, 0xFFFFFF, pose, buffer, lit);
        text(font, Integer.toString(shop.salesLeft()), 0.0F, -0.25F, shop.salesLeft() == 0 ? 0xFF5555 : 0x77DD77, pose, buffer, lit);
        pose.popPose();
    }

    private static void item(ItemStack stack, float x, float y, PoseStack pose, MultiBufferSource buffer, int light, PriceBoardBlockEntity board) {
        pose.pushPose();
        pose.translate(x, y, -0.36);
        pose.scale(ITEM_SCALE, ITEM_SCALE, ITEM_SCALE);
        Minecraft.getInstance().getItemRenderer().renderStatic(stack, ItemDisplayContext.GUI, light, OverlayTexture.NO_OVERLAY,
            pose, buffer, board.getLevel(), 0);
        pose.popPose();
    }

    private static void text(Font font, String text, float x, float y, int colour, PoseStack pose, MultiBufferSource buffer, int light) {
        pose.pushPose();
        pose.translate(x, y, -0.37);
        pose.scale(TEXT_SCALE, -TEXT_SCALE, TEXT_SCALE);
        font.drawInBatch(text, -font.width(text) / 2.0F, 0, colour, false, pose.last().pose(), buffer, Font.DisplayMode.NORMAL, 0, light);
        pose.popPose();
    }
}
