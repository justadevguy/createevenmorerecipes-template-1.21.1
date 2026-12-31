package com.more_recipes.even_more_recipes.millworks.pneumatic.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.more_recipes.even_more_recipes.millworks.pneumatic.TubeItem;
import com.simibubi.create.content.logistics.box.PackageItem;
import com.more_recipes.even_more_recipes.millworks.pneumatic.ClientFlights;
import com.more_recipes.even_more_recipes.trolley.Trains;
import com.more_recipes.even_more_recipes.trolley.TrolleyItem;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Client side of the Pneumatic Tubes. The stacks in the tubes are drawn from {@link ClientFlights} in one pass after the
 * block entities (the tubes are cutout glass, so they show through): there are at most 32 per network and none of the
 * tubes needs a renderer of its own, so an idle network costs nothing.
 */
public final class PneumaticsClient {

    private static final double MAX_DISTANCE_SQR = 96 * 96;
    private static final float WAGON_SPACING = 0.9f;

    private PneumaticsClient() {}

    public static void init(IEventBus modEventBus) {
        NeoForge.EVENT_BUS.addListener(PneumaticsClient::render);
        NeoForge.EVENT_BUS.addListener(PneumaticsClient::tick);
        NeoForge.EVENT_BUS.addListener(PneumaticsClient::loggedOut);
    }

    private static void tick(ClientTickEvent.Post event) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null)
            ClientFlights.clear();
        else if (!ClientFlights.isEmpty())
            ClientFlights.expire(level.getGameTime());
    }

    private static void loggedOut(ClientPlayerNetworkEvent.LoggingOut event) {
        ClientFlights.clear();
    }

    private static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES || ClientFlights.isEmpty())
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
        for (ClientFlights.Flight flight : ClientFlights.all()) {
            float d = flight.at(now, partial);
            if (d < 0)
                continue;
            Vec3 at = flight.item().position(Math.min(d, flight.item().length()));
            if (at.distanceToSqr(camera) > MAX_DISTANCE_SQR || !level.isLoaded(BlockPos.containing(at)))
                continue;
            ms.pushPose();
            ms.translate(at.x - camera.x, at.y - camera.y, at.z - camera.z);
            if (flight.item().stack.getItem() instanceof TrolleyItem) {
                // Trolleys hang from the rail: drawn lower, along the way they travel.
                ms.translate(0, -0.3, 0);
                ms.mulPose(Axis.YP.rotationDegrees(heading(flight.item(), d)));
            } else if (PackageItem.isPackage(flight.item().stack)) {
                // Packages (Logistics II package tubes) ride upright at box size, turned the way they travel.
                ms.mulPose(Axis.YP.rotationDegrees(heading(flight.item(), d)));
                ms.scale(0.6f, 0.6f, 0.6f);
            } else {
                ms.mulPose(Axis.YP.rotationDegrees((now + partial) * 6f));
                ms.scale(0.4f, 0.4f, 0.4f);
            }
            int light = LevelRenderer.getLightColor(level, BlockPos.containing(at));
            mc.getItemRenderer().renderStatic(flight.item().stack, ItemDisplayContext.GROUND, light, OverlayTexture.NO_OVERLAY,
                ms, buffer, level, (int) flight.item().id);
            ms.popPose();
            if (flight.item().stack.getItem() instanceof TrolleyItem && Trains.count(flight.item().stack) > 0)
                drawWagons(mc, level, ms, buffer, camera, flight.item(), d);
            drew = true;
        }
        if (drew)
            buffer.endBatch();
    }

    /** A train's wagons trail the tractor along the route, one car length apart (none before the start of the route). */
    private static void drawWagons(Minecraft mc, ClientLevel level, PoseStack ms, MultiBufferSource buffer, Vec3 camera,
                                   TubeItem train, float head) {
        float d = Math.min(head, train.length());
        for (ItemStack wagon : Trains.wagons(train.stack)) {
            d -= WAGON_SPACING;
            if (d < 0)
                return;
            Vec3 at = train.position(d);
            ms.pushPose();
            ms.translate(at.x - camera.x, at.y - camera.y - 0.3, at.z - camera.z);
            ms.mulPose(Axis.YP.rotationDegrees(heading(train, d)));
            int light = LevelRenderer.getLightColor(level, BlockPos.containing(at));
            mc.getItemRenderer().renderStatic(wagon, ItemDisplayContext.GROUND, light, OverlayTexture.NO_OVERLAY, ms, buffer,
                level, (int) train.id);
            ms.popPose();
        }
    }

    /** Yaw of the route's horizontal step at distance {@code d} (vertical steps keep the last horizontal one). */
    private static float heading(TubeItem item, float d) {
        int k = Math.max(0, Math.min(item.length() - 1, (int) Math.floor(d)));
        for (int i = k; i >= 0; i--) {
            Direction dir = Direction.from3DDataValue(item.route[i]);
            if (dir.getAxis().isHorizontal())
                return -dir.toYRot();
        }
        return 0;
    }
}
