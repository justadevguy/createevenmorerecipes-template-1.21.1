package com.more_recipes.even_more_recipes.postal.client;

import com.more_recipes.even_more_recipes.postal.shelf.PackageShelfBlock;
import com.more_recipes.even_more_recipes.postal.shelf.PackageShelfBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** Draws the packages on the two boards of a Package Shelf (up to six small items; skips empty slots, no work when empty). */
public class PackageShelfRenderer implements BlockEntityRenderer<PackageShelfBlockEntity> {

    private static final float SCALE = 0.36F;

    public PackageShelfRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(PackageShelfBlockEntity shelf, float partialTick, PoseStack pose, MultiBufferSource buffer, int light, int overlay) {
        if (shelf.getLevel() == null || shelf.isEmpty())
            return;
        Direction facing = shelf.getBlockState().getValue(PackageShelfBlock.FACING);
        int lit = LevelRenderer.getLightColor(shelf.getLevel(), shelf.getBlockPos().relative(facing));
        for (int slot = 0; slot < PackageShelfBlockEntity.SLOTS; slot++) {
            ItemStack stack = shelf.stackAt(slot);
            if (stack.isEmpty())
                continue;
            int column = slot % 3;
            boolean top = slot >= 3;
            pose.pushPose();
            pose.translate(0.5, 0, 0.5);
            pose.mulPose(com.mojang.math.Axis.YP.rotationDegrees(-facing.toYRot() + 180));
            // north-facing frame: the front is -z, the viewer's left is +x, so column 0 sits at +x
            pose.translate((1 - column) * -0.3, (top ? 10.0 : 2.0) / 16.0 + SCALE / 2, 0);
            pose.scale(SCALE, SCALE, SCALE);
            net.minecraft.client.Minecraft.getInstance().getItemRenderer().renderStatic(stack, ItemDisplayContext.FIXED, lit,
                OverlayTexture.NO_OVERLAY, pose, buffer, shelf.getLevel(), slot);
            pose.popPose();
        }
    }
}
