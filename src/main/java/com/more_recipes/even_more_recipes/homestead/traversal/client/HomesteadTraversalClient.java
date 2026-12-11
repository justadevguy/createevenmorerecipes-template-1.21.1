package com.more_recipes.even_more_recipes.homestead.traversal.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.more_recipes.even_more_recipes.homestead.traversal.HomesteadTraversal;
import com.more_recipes.even_more_recipes.homestead.traversal.WheelbarrowEntity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

public final class HomesteadTraversalClient {

    private HomesteadTraversalClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(HomesteadTraversalClient::registerRenderers);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(HomesteadTraversal.WHEELBARROW_ENTITY.get(), WheelbarrowRenderer::new);
    }

    private static class WheelbarrowRenderer extends EntityRenderer<WheelbarrowEntity> {
        protected WheelbarrowRenderer(EntityRendererProvider.Context ctx) {
            super(ctx);
        }

        @Override
        public void render(WheelbarrowEntity entity, float yaw, float partialTicks, PoseStack pose,
                           MultiBufferSource buffer, int light) {
            pose.pushPose();
            pose.translate(-0.4, 0.1, -0.4);
            pose.scale(0.8f, 0.65f, 0.8f);
            Minecraft.getInstance().getBlockRenderer().renderSingleBlock(
                Blocks.OAK_PLANKS.defaultBlockState(), pose, buffer, light, OverlayTexture.NO_OVERLAY);
            pose.popPose();
        }

        @Override
        public ResourceLocation getTextureLocation(WheelbarrowEntity entity) {
            return ResourceLocation.withDefaultNamespace("textures/block/oak_planks.png");
        }
    }
}
