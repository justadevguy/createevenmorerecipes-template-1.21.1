package com.more_recipes.even_more_recipes.trolley.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.more_recipes.even_more_recipes.trolley.TrolleyDisplayStandBlockEntity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** Draws the trolley on a Trolley Display Stand: through the item renderer (so the paint band and tank tint show), turning slowly, a little above the plate. */
public class TrolleyDisplayStandRenderer implements BlockEntityRenderer<TrolleyDisplayStandBlockEntity> {

    /** Degrees per tick. */
    private static final float SPIN = 1.5f;

    public TrolleyDisplayStandRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(TrolleyDisplayStandBlockEntity stand, float partialTick, PoseStack ps, MultiBufferSource buffer, int light, int overlay) {
        ItemStack trolley = stand.trolley();
        if (trolley.isEmpty() || stand.getLevel() == null)
            return;
        float time = stand.getLevel().getGameTime() + partialTick;
        ps.pushPose();
        ps.translate(0.5, 0.95, 0.5);
        ps.mulPose(Axis.YP.rotationDegrees(time * SPIN));
        ps.scale(1.1f, 1.1f, 1.1f);
        Minecraft.getInstance().getItemRenderer().renderStatic(trolley, ItemDisplayContext.GROUND, light,
            OverlayTexture.NO_OVERLAY, ps, buffer, stand.getLevel(), (int) stand.getBlockPos().asLong());
        ps.popPose();
    }
}
