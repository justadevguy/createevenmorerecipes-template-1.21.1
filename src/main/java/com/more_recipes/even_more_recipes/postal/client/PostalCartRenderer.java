package com.more_recipes.even_more_recipes.postal.client;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.postal.cart.PostalCartEntity;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MinecartRenderer;
import net.minecraft.resources.ResourceLocation;

/** The vanilla minecart model with a tinted texture per cart (the Package Crate rides inside as the display block). */
public class PostalCartRenderer extends MinecartRenderer<PostalCartEntity> {

    private static final ResourceLocation PARCEL = ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "textures/entity/parcel_cart.png");
    private static final ResourceLocation FREIGHT = ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "textures/entity/freight_cart.png");

    public PostalCartRenderer(EntityRendererProvider.Context context, ModelLayerLocation layer) {
        super(context, layer);
    }

    @Override
    public ResourceLocation getTextureLocation(PostalCartEntity cart) {
        return cart.isFreight() ? FREIGHT : PARCEL;
    }
}
