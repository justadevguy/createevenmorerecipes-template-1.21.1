package com.more_recipes.even_more_recipes.logistics2.cannon.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.more_recipes.even_more_recipes.logistics2.cannon.CannonTier;
import com.more_recipes.even_more_recipes.logistics2.cannon.ClientShots;
import com.more_recipes.even_more_recipes.logistics2.cannon.PackageCannonBlockEntity;
import com.more_recipes.even_more_recipes.logistics2.cannon.PackageCannons;
import com.more_recipes.even_more_recipes.logistics2.gateway.LogisticsGateways;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.content.kinetics.base.OrientedRotatingVisual;
import com.simibubi.create.foundation.blockEntity.renderer.SmartBlockEntityRenderer;

import dev.engine_room.flywheel.lib.model.Models;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Client side of Logistics II chat 5: the cannon shots in the air (drawn from {@link ClientShots} in one pass after the
 * block entities, so an idle world costs nothing), the cannons' half shaft below, and the value boxes of the Landing
 * Net and the Network Gateway.
 */
public final class CannonClient {

    private static final double MAX_DISTANCE_SQR = 128 * 128;

    private CannonClient() {}

    /** Client mod construction. */
    public static void init() {
        NeoForge.EVENT_BUS.addListener(CannonClient::render);
        NeoForge.EVENT_BUS.addListener(CannonClient::tick);
        NeoForge.EVENT_BUS.addListener(CannonClient::loggedOut);
    }

    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        for (CannonTier tier : CannonTier.values())
            event.registerBlockEntityRenderer(PackageCannons.CANNONS.get(tier).type().get(), ShaftRenderer::new);
        event.registerBlockEntityRenderer(PackageCannons.NET_BE.get(), SmartBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(LogisticsGateways.GATEWAY_BE.get(), SmartBlockEntityRenderer::new);
    }

    public static void registerVisuals() {
        for (CannonTier tier : CannonTier.values())
            SimpleBlockEntityVisualizer.builder(PackageCannons.CANNONS.get(tier).type().get())
                .factory((context, be, partialTick) -> new OrientedRotatingVisual<>(context, be, partialTick,
                    Direction.SOUTH, Direction.DOWN, Models.partial(AllPartialModels.SHAFT_HALF)))
                .skipVanillaRender(be -> true)
                .apply();
    }

    /** The half shaft under a cannon when Flywheel is off. */
    static class ShaftRenderer extends KineticBlockEntityRenderer<PackageCannonBlockEntity> {
        ShaftRenderer(BlockEntityRendererProvider.Context context) {
            super(context);
        }

        @Override
        protected SuperByteBuffer getRotatedModel(PackageCannonBlockEntity be, BlockState state) {
            return CachedBuffers.partialFacing(AllPartialModels.SHAFT_HALF, state, Direction.DOWN);
        }
    }

    private static void tick(ClientTickEvent.Post event) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null)
            ClientShots.clear();
        else if (!ClientShots.isEmpty())
            ClientShots.expire(level.getGameTime());
    }

    private static void loggedOut(ClientPlayerNetworkEvent.LoggingOut event) {
        ClientShots.clear();
    }

    private static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES || ClientShots.isEmpty())
            return;
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null)
            return;
        Vec3 camera = event.getCamera().getPosition();
        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        long now = level.getGameTime();
        PoseStack ms = event.getPoseStack();
        MultiBufferSource.BufferSource buffer = mc.renderBuffers().bufferSource();
        boolean drew = false;
        for (ClientShots.Flying flying : ClientShots.all()) {
            float t = flying.progress(now, partial);
            if (t < 0 || t > 1)
                continue;
            Vec3 at = flying.arc().at(t);
            if (at.distanceToSqr(camera) > MAX_DISTANCE_SQR)
                continue;
            ms.pushPose();
            ms.translate(at.x - camera.x, at.y - camera.y, at.z - camera.z);
            // Tumbles end over end along the way it flies.
            Vec3 to = flying.arc().to(), from = flying.arc().from();
            float yaw = (float) Math.toDegrees(Math.atan2(to.x - from.x, to.z - from.z));
            ms.mulPose(Axis.YP.rotationDegrees(yaw));
            ms.mulPose(Axis.XP.rotationDegrees(t * 540f));
            ms.scale(0.7f, 0.7f, 0.7f);
            int light = LevelRenderer.getLightColor(level, BlockPos.containing(at));
            mc.getItemRenderer().renderStatic(flying.shot().stack(), ItemDisplayContext.GROUND, light, OverlayTexture.NO_OVERLAY,
                ms, buffer, level, (int) flying.shot().id());
            ms.popPose();
            drew = true;
        }
        if (drew)
            buffer.endBatch();
    }
}
