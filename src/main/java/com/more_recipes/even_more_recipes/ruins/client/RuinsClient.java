package com.more_recipes.even_more_recipes.ruins.client;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.ruins.ArtificerEntity;
import com.more_recipes.even_more_recipes.ruins.Ruins;
import net.minecraft.client.model.BoggedModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.BreezeRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.EvokerRenderer;
import net.minecraft.client.renderer.entity.PillagerRenderer;
import net.minecraft.client.renderer.entity.SkeletonRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.entity.VindicatorRenderer;
import net.minecraft.client.renderer.entity.layers.SkeletonClothingLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Bogged;
import net.minecraft.world.entity.monster.Pillager;
import net.minecraft.world.entity.monster.Vindicator;
import net.minecraft.world.entity.monster.breeze.Breeze;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Renderers: vanilla models with our textures (tools/ruins/gen_ruins.py); the Bulwark also carries a tower shield. */
public final class RuinsClient {
    private RuinsClient() {
    }

    private static ResourceLocation texture(String name) {
        return ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "textures/entity/ruins/" + name + ".png");
    }

    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(Ruins.SAPPER.get(), context -> new PillagerRenderer(context) {
            private final ResourceLocation texture = texture("sapper");

            @Override
            public ResourceLocation getTextureLocation(Pillager entity) {
                return texture;
            }
        });
        event.registerEntityRenderer(Ruins.BULWARK.get(), context -> {
            VindicatorRenderer renderer = new VindicatorRenderer(context) {
                private final ResourceLocation texture = texture("bulwark");

                @Override
                public ResourceLocation getTextureLocation(Vindicator entity) {
                    return texture;
                }
            };
            renderer.addLayer(new TowerShieldLayer(renderer, texture("tower_shield")));
            return renderer;
        });
        event.registerEntityRenderer(Ruins.IRON_MARSHAL.get(), context -> new VindicatorRenderer(context) {
            private final ResourceLocation texture = texture("iron_marshal");

            @Override
            public ResourceLocation getTextureLocation(Vindicator entity) {
                return texture;
            }
        });
        event.registerEntityRenderer(Ruins.FIELD_ARTIFICER.get(), context -> new EvokerRenderer<ArtificerEntity>(context) {
            private final ResourceLocation texture = texture("field_artificer");

            @Override
            public ResourceLocation getTextureLocation(ArtificerEntity entity) {
                return texture;
            }
        });
        event.registerEntityRenderer(Ruins.MIRE_STALKER.get(), MireStalkerRenderer::new);
        event.registerEntityRenderer(Ruins.SQUALL_TROOPER.get(), context -> new BreezeRenderer(context) {
            private final ResourceLocation texture = texture("squall_trooper");

            @Override
            public ResourceLocation getTextureLocation(Breeze entity) {
                return texture;
            }
        });
        event.registerEntityRenderer(Ruins.SAPPER_CHARGE.get(), ThrownItemRenderer::new);
    }

    private static class MireStalkerRenderer extends SkeletonRenderer<Bogged> {
        private final ResourceLocation texture = texture("mire_stalker");

        MireStalkerRenderer(EntityRendererProvider.Context context) {
            super(context, ModelLayers.BOGGED_INNER_ARMOR, ModelLayers.BOGGED_OUTER_ARMOR,
                new BoggedModel(context.bakeLayer(ModelLayers.BOGGED)));
            addLayer(new SkeletonClothingLayer<>(this, context.getModelSet(), ModelLayers.BOGGED_OUTER_LAYER,
                texture("mire_stalker_overlay")));
        }

        @Override
        public ResourceLocation getTextureLocation(Bogged entity) {
            return texture;
        }
    }
}
