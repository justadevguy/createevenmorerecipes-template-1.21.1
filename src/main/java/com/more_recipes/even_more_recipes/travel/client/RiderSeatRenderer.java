package com.more_recipes.even_more_recipes.travel.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.more_recipes.even_more_recipes.travel.RiderSeatEntity;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;

/** Draws the seat's item model: the plate under the rider, two straps and the rail wheels above. */
public class RiderSeatRenderer extends EntityRenderer<RiderSeatEntity> {

    private final ItemRenderer items;

    public RiderSeatRenderer(EntityRendererProvider.Context context) {
        super(context);
        items = context.getItemRenderer();
    }

    @Override
    public void render(RiderSeatEntity entity, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        pose.pushPose();
        pose.translate(0, 0.15, 0);
        pose.mulPose(Axis.YP.rotationDegrees(-entity.getYRot()));
        items.renderStatic(entity.seat(), ItemDisplayContext.NONE, light, OverlayTexture.NO_OVERLAY, pose, buffers,
            entity.level(), entity.getId());
        pose.popPose();
        super.render(entity, yaw, partialTick, pose, buffers, light);
    }

    @SuppressWarnings("deprecation")
    @Override
    public ResourceLocation getTextureLocation(RiderSeatEntity entity) {
        return InventoryMenu.BLOCK_ATLAS;
    }
}
