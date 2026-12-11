package com.more_recipes.even_more_recipes.tacz.armory.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.more_recipes.even_more_recipes.tacz.armory.WeaponRackBlock;
import com.more_recipes.even_more_recipes.tacz.armory.WeaponRackBlockEntity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** Draws the rack's four items flat on the plate: two rows of two, each tilted like a hung weapon. */
public class WeaponRackRenderer implements BlockEntityRenderer<WeaponRackBlockEntity> {
    public WeaponRackRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(WeaponRackBlockEntity rack, float partialTick, PoseStack pose, MultiBufferSource buffer, int light, int overlay) {
        Direction facing = rack.getBlockState().getValue(WeaponRackBlock.FACING);
        for (int i = 0; i < WeaponRackBlockEntity.SLOTS; i++) {
            ItemStack stack = rack.get(i);
            if (stack.isEmpty())
                continue;
            pose.pushPose();
            pose.translate(0.5, 0.5, 0.5);
            // models look out along -Z (north): turn to the facing
            pose.mulPose(Axis.YP.rotationDegrees(-facing.toYRot() + 180));
            double x = (i % 2 == 0 ? -0.24 : 0.24);
            double y = (i < 2 ? 0.24 : -0.24);
            pose.translate(x, y, 0.5 - 0.12);
            pose.mulPose(Axis.ZP.rotationDegrees(-45));
            pose.scale(0.62f, 0.62f, 0.62f);
            Minecraft.getInstance().getItemRenderer().renderStatic(stack, ItemDisplayContext.FIXED, light, overlay, pose, buffer,
                rack.getLevel(), (int) rack.getBlockPos().asLong() + i);
            pose.popPose();
        }
    }
}
