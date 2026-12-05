package com.more_recipes.even_more_recipes.kinetic.goggles.client;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.ItemDisplayContext;
import net.neoforged.neoforge.client.model.BakedModelWrapper;

/**
 * Create's trick for its goggles: the item is a flat sprite everywhere except on a head, where the 3D goggles model
 * (a partial) is drawn instead. Vanilla's head layer renders any non-armor head item with the HEAD context.
 */
public class KineticGogglesModel extends BakedModelWrapper<BakedModel> {

    public KineticGogglesModel(BakedModel template) {
        super(template);
    }

    @Override
    public BakedModel applyTransform(ItemDisplayContext context, PoseStack poseStack, boolean leftHanded) {
        if (context == ItemDisplayContext.HEAD)
            return KineticGogglesClient.WORN_MODEL.get().applyTransform(context, poseStack, leftHanded);
        return super.applyTransform(context, poseStack, leftHanded);
    }
}
