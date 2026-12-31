package com.more_recipes.even_more_recipes.dread.client;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.dread.Dread;
import net.minecraft.client.renderer.entity.WitherSkeletonRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.WitherSkeleton;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;

/** Purple tint for the Dread spawner and vault (their models reuse vanilla's ominous textures with a tint index). */
@EventBusSubscriber(modid = CreateEvenMoreRecipes.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class DreadClient {

    private static final int TINT = 0xC070FF;

    private static final ResourceLocation SKIN =
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "textures/entity/dread_guardian.png");

    private DreadClient() {}

    @SubscribeEvent
    public static void blockColors(RegisterColorHandlersEvent.Block event) {
        event.register((state, level, pos, index) -> TINT, Dread.SPAWNER.get(), Dread.VAULT.get());
    }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(Dread.GUARDIAN.get(), context -> new WitherSkeletonRenderer(context) {
            @Override
            public ResourceLocation getTextureLocation(WitherSkeleton entity) {
                return SKIN;
            }
        });
    }

    @SubscribeEvent
    public static void itemColors(RegisterColorHandlersEvent.Item event) {
        event.register((stack, index) -> 0xFF000000 | TINT, Dread.SPAWNER.get(), Dread.VAULT.get());
    }
}
