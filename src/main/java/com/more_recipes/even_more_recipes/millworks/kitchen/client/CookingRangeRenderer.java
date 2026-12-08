package com.more_recipes.even_more_recipes.millworks.kitchen.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.more_recipes.even_more_recipes.millworks.kitchen.CookingRangeBlockEntity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** The food on the Cooking Range's hob: the six cooking slots as small flat items, drawn only when non-empty. */
public class CookingRangeRenderer implements BlockEntityRenderer<CookingRangeBlockEntity> {

    public CookingRangeRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(CookingRangeBlockEntity range, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight, int packedOverlay) {
        if (range.getLevel() == null)
            return;
        int light = LevelRenderer.getLightColor(range.getLevel(), range.getBlockPos().above());
        for (int slot = 0; slot < CookingRangeBlockEntity.COOKING_SLOTS; slot++) {
            ItemStack stack = range.inv.getStackInSlot(slot);
            if (stack.isEmpty())
                continue;
            poseStack.pushPose();
            poseStack.translate(0.24 + (slot % 3) * 0.26, 1.02, 0.30 + (slot / 3) * 0.40);
            poseStack.mulPose(Axis.XP.rotationDegrees(90));
            poseStack.scale(0.3f, 0.3f, 0.3f);
            Minecraft.getInstance().getItemRenderer().renderStatic(stack, ItemDisplayContext.FIXED, light,
                OverlayTexture.NO_OVERLAY, poseStack, buffer, range.getLevel(), (int) range.getBlockPos().asLong() + slot);
            poseStack.popPose();
        }
    }
}
