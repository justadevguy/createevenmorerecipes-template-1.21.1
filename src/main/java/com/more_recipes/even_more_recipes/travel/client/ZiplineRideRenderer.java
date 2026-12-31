package com.more_recipes.even_more_recipes.travel.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.more_recipes.even_more_recipes.travel.zip.ZiplineRideEntity;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;

/** Draws the pulley on the cable above the rider, or the parcel hanging under it. */
public class ZiplineRideRenderer extends EntityRenderer<ZiplineRideEntity> {

    private final ItemRenderer items;

    public ZiplineRideRenderer(EntityRendererProvider.Context context) {
        super(context);
        items = context.getItemRenderer();
    }

    @Override
    public void render(ZiplineRideEntity entity, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers,
            int light) {
        pose.pushPose();
        pose.translate(0, entity.hasRider() ? ZiplineRideEntity.RIDER_DROP : 0.2, 0);
        pose.mulPose(Axis.YP.rotationDegrees(90 - entity.getYRot()));
        items.renderStatic(entity.carried(), ItemDisplayContext.FIXED, light, OverlayTexture.NO_OVERLAY, pose, buffers,
            entity.level(), entity.getId());
        pose.popPose();
        super.render(entity, yaw, partialTick, pose, buffers, light);
    }

    @SuppressWarnings("deprecation")
    @Override
    public ResourceLocation getTextureLocation(ZiplineRideEntity entity) {
        return InventoryMenu.BLOCK_ATLAS;
    }
}
