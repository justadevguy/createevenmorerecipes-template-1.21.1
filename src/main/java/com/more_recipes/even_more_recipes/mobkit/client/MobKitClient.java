package com.more_recipes.even_more_recipes.mobkit.client;

import com.more_recipes.even_more_recipes.mobkit.BodySpec;
import com.more_recipes.even_more_recipes.mobkit.GeneratedBodies;
import net.minecraft.client.renderer.entity.IllusionerRenderer;
import net.minecraft.client.renderer.entity.RavagerRenderer;
import net.minecraft.world.entity.monster.Illusioner;
import net.minecraft.world.entity.monster.Ravager;
import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.mobkit.MobKit;
import com.more_recipes.even_more_recipes.mobkit.MobSpec;
import com.more_recipes.even_more_recipes.ruins.client.TowerShieldLayer;
import net.minecraft.client.model.BoggedModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.BreezeRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.EvokerRenderer;
import net.minecraft.client.renderer.entity.PillagerRenderer;
import net.minecraft.client.renderer.entity.SkeletonRenderer;
import net.minecraft.client.renderer.entity.SpiderRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.entity.VindicatorRenderer;
import net.minecraft.client.renderer.entity.ZombieRenderer;
import net.minecraft.client.renderer.entity.layers.SkeletonClothingLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.renderer.entity.WolfRenderer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.monster.Bogged;
import net.minecraft.world.entity.monster.Pillager;
import net.minecraft.world.entity.monster.SpellcasterIllager;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.entity.monster.Vindicator;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.monster.breeze.Breeze;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import com.more_recipes.even_more_recipes.mobkit.GeneratedMobs;
import net.minecraft.client.renderer.entity.MobRenderer;

/** The table enemies are drawn as the vanilla mob they are built on, with their own texture. */
public final class MobKitClient {
    private MobKitClient() {
    }

    /** The walker machine model at a smaller size, for a player's own walker. */
    @SuppressWarnings("unchecked")
    public static <T extends Mob> MobRenderer<T, ?> walker(EntityRendererProvider.Context context, ResourceLocation skin, float scale) {
        MachineModels.Renderer renderer = new MachineModels.Renderer(context, true, skin);
        renderer.scale = scale;
        return (MobRenderer<T, ?>) (MobRenderer<?, ?>) renderer;
    }

    private static ResourceLocation texture(String name) {
        return ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "textures/entity/mobs/" + name + ".png");
    }

    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        for (MobSpec spec : GeneratedMobs.MOBS)
            register(event, spec);
        event.registerEntityRenderer(MobKit.LOB.get(), ThrownItemRenderer::new);
    }

    @SuppressWarnings("unchecked")
    private static <T extends Entity> EntityType<T> type(MobSpec spec) {
        return (EntityType<T>) MobKit.MOBS.get(spec.id()).get();
    }

    private static void register(EntityRenderersEvent.RegisterRenderers event, MobSpec spec) {
        ResourceLocation skin = texture(spec.id());
        switch (spec.base()) {
            case "zombie", "husk" -> event.<Zombie>registerEntityRenderer(type(spec), context -> new ZombieRenderer(context) {
                @Override
                public ResourceLocation getTextureLocation(Zombie entity) {
                    return skin;
                }
            });
            case "skeleton", "stray" -> event.<AbstractSkeleton>registerEntityRenderer(type(spec),
                context -> new SkeletonRenderer<AbstractSkeleton>(context) {
                    @Override
                    public ResourceLocation getTextureLocation(AbstractSkeleton entity) {
                        return skin;
                    }
                });
            case "bogged" -> event.<Bogged>registerEntityRenderer(type(spec), context -> new Boggeds(context, spec.id()));
            case "spider" -> event.<Spider>registerEntityRenderer(type(spec), context -> new SpiderRenderer<Spider>(context) {
                @Override
                public ResourceLocation getTextureLocation(Spider entity) {
                    return skin;
                }
            });
            case "breeze" -> event.<Breeze>registerEntityRenderer(type(spec), context -> new BreezeRenderer(context) {
                @Override
                public ResourceLocation getTextureLocation(Breeze entity) {
                    return skin;
                }
            });
            case "pillager" -> event.<Pillager>registerEntityRenderer(type(spec), context -> new PillagerRenderer(context) {
                @Override
                public ResourceLocation getTextureLocation(Pillager entity) {
                    return skin;
                }
            });
            case "vindicator" -> event.<Vindicator>registerEntityRenderer(type(spec), context -> {
                VindicatorRenderer renderer = new VindicatorRenderer(context) {
                    @Override
                    public ResourceLocation getTextureLocation(Vindicator entity) {
                        return skin;
                    }
                };
                if (spec.power("shield") != null)
                    renderer.addLayer(new TowerShieldLayer(renderer, texture(spec.id() + "_shield")));
                return renderer;
            });
            case "wolf" -> event.<Wolf>registerEntityRenderer(type(spec), context -> new WolfRenderer(context) {
                @Override
                public ResourceLocation getTextureLocation(Wolf entity) {
                    return skin;
                }
            });
            case "illusioner" -> event.<Illusioner>registerEntityRenderer(type(spec), context -> new IllusionerRenderer(context) {
                @Override
                public ResourceLocation getTextureLocation(Illusioner entity) {
                    return skin;
                }
            });
            case "ravager" -> event.<Ravager>registerEntityRenderer(type(spec), context -> new RavagerRenderer(context) {
                @Override
                public ResourceLocation getTextureLocation(Ravager entity) {
                    return skin;
                }
            });
            case "colossus" -> event.<Mob>registerEntityRenderer(type(spec),
                context -> new MachineModels.Colossus(context, skin));
            case "walker", "turret" -> event.<Mob>registerEntityRenderer(type(spec),
                context -> new MachineModels.Renderer(context, spec.base().equals("walker"), skin));
            case "body" -> {
                BodySpec body = GeneratedBodies.BODIES.get(spec.id());
                event.<Mob>registerEntityRenderer(type(spec), context -> new BoxModel.Renderer<>(context, body.model(), skin,
                    body.shadow()));
            }
            case "drone" -> event.<Mob>registerEntityRenderer(type(spec), context -> new MachineModels.Drone(context, skin));
            default -> event.<SpellcasterIllager>registerEntityRenderer(type(spec),
                context -> new EvokerRenderer<SpellcasterIllager>(context) {
                    @Override
                    public ResourceLocation getTextureLocation(SpellcasterIllager entity) {
                        return skin;
                    }
                });
        }
    }

    private static final class Boggeds extends SkeletonRenderer<Bogged> {
        private final ResourceLocation skin;

        Boggeds(EntityRendererProvider.Context context, String id) {
            super(context, ModelLayers.BOGGED_INNER_ARMOR, ModelLayers.BOGGED_OUTER_ARMOR,
                new BoggedModel(context.bakeLayer(ModelLayers.BOGGED)));
            skin = texture(id);
            addLayer(new SkeletonClothingLayer<>(this, context.getModelSet(), ModelLayers.BOGGED_OUTER_LAYER,
                texture(id + "_overlay")));
        }

        @Override
        public ResourceLocation getTextureLocation(Bogged entity) {
            return skin;
        }
    }
}
