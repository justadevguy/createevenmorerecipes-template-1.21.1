package com.more_recipes.even_more_recipes.travel.client;

import com.more_recipes.even_more_recipes.travel.flight.GliderItem;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.ElytraLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/** The vanilla elytra wings with a glider's texture. */
public class GliderLayer<T extends LivingEntity, M extends EntityModel<T>> extends ElytraLayer<T, M> {

    public GliderLayer(RenderLayerParent<T, M> parent, EntityModelSet models) {
        super(parent, models);
    }

    @Override
    public boolean shouldRender(ItemStack stack, T entity) {
        return stack.getItem() instanceof GliderItem;
    }

    @Override
    public ResourceLocation getElytraTexture(ItemStack stack, T entity) {
        return ((GliderItem) stack.getItem()).texture();
    }
}
