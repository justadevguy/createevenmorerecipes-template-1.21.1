package com.more_recipes.even_more_recipes.travel.client;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

import com.mojang.blaze3d.vertex.PoseStack;
import com.more_recipes.even_more_recipes.travel.rope.CarrierTier;
import com.more_recipes.even_more_recipes.travel.rope.RopewayCarEntity;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/** Draws the car around its riders. */
public class RopewayCarRenderer extends EntityRenderer<RopewayCarEntity> {

    private final ItemRenderer items;

    public RopewayCarRenderer(EntityRendererProvider.Context context) {
        super(context);
        items = context.getItemRenderer();
    }

    @Override
    public void render(RopewayCarEntity car, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers,
            int light) {
        pose.pushPose();
        pose.translate(0, RopewayCarEntity.DROP - 1, 0);
        Vec3 heading = Vec3.directionFromRotation(0, car.getYRot());
        RopewayDriveRenderer.drawCar(items, stack(car.tier()), ItemStack.EMPTY, heading, pose, buffers, light, car.level());
        pose.popPose();
        super.render(car, yaw, partialTick, pose, buffers, light);
    }

    private static ItemStack stack(CarrierTier tier) {
        return new ItemStack(BuiltInRegistries.ITEM.get(
            ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, tier.id)));
    }

    @SuppressWarnings("deprecation")
    @Override
    public ResourceLocation getTextureLocation(RopewayCarEntity car) {
        return InventoryMenu.BLOCK_ATLAS;
    }
}
