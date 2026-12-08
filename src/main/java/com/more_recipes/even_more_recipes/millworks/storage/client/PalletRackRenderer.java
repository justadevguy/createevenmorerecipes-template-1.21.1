package com.more_recipes.even_more_recipes.millworks.storage.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.more_recipes.even_more_recipes.millworks.storage.MillStorage;
import com.more_recipes.even_more_recipes.millworks.storage.PalletRackBlock;
import com.more_recipes.even_more_recipes.millworks.storage.PalletRackBlockEntity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** Draws each stored stack on its shelf (2 shelves x 2 columns); only non-empty slots cost anything. */
public class PalletRackRenderer implements BlockEntityRenderer<PalletRackBlockEntity> {

    public PalletRackRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(PalletRackBlockEntity be, float partialTick, PoseStack pose, MultiBufferSource buffers, int light,
                       int overlay) {
        for (int i = 0; i < MillStorage.RACK_SLOTS; i++) {
            ItemStack stack = be.handler().getStackInSlot(i);
            if (stack.isEmpty())
                continue;
            float x = (i % 2 == 0 ? -0.22f : 0.22f);
            float y = (i / 2 == 0 ? 1.0f : 8.0f) / 16f + 0.17f;
            int copies = Math.min(3, 1 + stack.getCount() / 22);
            for (int c = 0; c < copies; c++) {
                pose.pushPose();
                pose.translate(0.5, 0.0, 0.5);
                pose.mulPose(Axis.YP.rotationDegrees(-be.getBlockState().getValue(PalletRackBlock.FACING).toYRot()));
                pose.translate(x, y + c * 0.07, -0.02 * c);
                pose.scale(1.1f, 1.1f, 1.1f);
                Minecraft.getInstance().getItemRenderer().renderStatic(stack, ItemDisplayContext.GROUND, light,
                    OverlayTexture.NO_OVERLAY, pose, buffers, be.getLevel(), (int) be.getBlockPos().asLong() + i);
                pose.popPose();
            }
        }
    }
}
