package com.more_recipes.even_more_recipes.logistics_node.client;

import java.util.Map;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.more_recipes.even_more_recipes.logistics_node.AddressFilter;
import com.more_recipes.even_more_recipes.logistics_node.LogisticsNodePackets;
import com.more_recipes.even_more_recipes.logistics_node.LogisticsNodes;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorBlockEntity;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorInteractionHandler;

import dev.ryanhcode.sable.companion.ClientSubLevelAccess;
import dev.ryanhcode.sable.companion.SableCompanion;
import dev.ryanhcode.sable.companion.math.Pose3dc;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;

import org.joml.Quaternionf;
import org.joml.Vector3dc;

/** Client side of the Logistics Node: clicking chains with it, drawing nodes on chains, and its screen. */
public final class LogisticsNodeClient {

    private LogisticsNodeClient() {}

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(LogisticsNodeClient::registerScreens);
        NeoForge.EVENT_BUS.addListener(LogisticsNodeClient::renderNodes);
    }

    private static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(LogisticsNodes.MENU.get(), LogisticsNodeScreen::new);
    }

    public static boolean holdingNode() {
        LocalPlayer player = Minecraft.getInstance().player;
        return player != null && LogisticsNodes.isNode(player.getMainHandItem());
    }

    /**
     * Create's ChainConveyorInteractionHandler.onUse, for a held Logistics Node: clicking a highlighted chain sends
     * {@link LogisticsNodePackets.Use}. Returns whether the click was handled.
     */
    public static boolean onChainUse() {
        if (!holdingNode())
            return false;
        BlockPos lift = ChainConveyorInteractionHandler.selectedLift;
        if (lift == null)
            return false;
        BlockPos connection = ChainConveyorInteractionHandler.selectedConnection;
        if (connection == null) {
            Minecraft.getInstance().player.displayClientMessage(
                Component.translatable("item.createevenmorerecipes.logistics_node.hint"), true);
            return true;
        }
        PacketDistributor.sendToServer(new LogisticsNodePackets.Use(lift, connection));
        return true;
    }

    /** Draws each node's item model halfway along its chain (once per link, from whichever end is in the cache). */
    private static void renderNodes(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES)
            return;
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null)
            return;

        Vec3 camera = event.getCamera().getPosition();
        float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        PoseStack ms = event.getPoseStack();
        MultiBufferSource.BufferSource buffer = mc.renderBuffers().bufferSource();
        ItemStack plain = new ItemStack(LogisticsNodes.ITEM.get());
        ItemStack smart = new ItemStack(LogisticsNodes.SMART_ITEM.get());
        ItemStack switchNode = new ItemStack(LogisticsNodes.SWITCH_ITEM.get());
        ItemStack balancer = new ItemStack(LogisticsNodes.BALANCER_ITEM.get());
        boolean drew = false;

        for (BlockPos pos : ChainConveyorInteractionHandler.loadedChains.get(level).asMap().keySet()) {
            if (!(level.getBlockEntity(pos) instanceof ChainConveyorBlockEntity be))
                continue;
            Map<BlockPos, AddressFilter> nodes = LogisticsNodes.nodes(be);
            if (nodes.isEmpty())
                continue;
            for (Map.Entry<BlockPos, AddressFilter> node : nodes.entrySet()) {
                BlockPos connection = node.getKey();
                AddressFilter shown = node.getValue();
                ItemStack stack = shown.isSwitch() ? switchNode : shown.isBalancer() ? balancer : shown.smart() ? smart : plain;
                // Both ends hold the node: draw it from the end whose offset points "up" the ordering,
                // unless the other end isn't there to draw it.
                ChainConveyorBlockEntity other = LogisticsNodes.other(be, connection);
                if (connection.compareTo(BlockPos.ZERO) < 0 && other != null
                    && LogisticsNodes.get(other, connection.multiply(-1)) != null)
                    continue;

                Vec3 center = LogisticsNodes.linkCenter(pos, connection);
                float yaw = (float) Math.toDegrees(Math.atan2(connection.getX(), connection.getZ()));
                double horizontal = Math.sqrt(connection.getX() * connection.getX() + connection.getZ() * connection.getZ());
                float pitch = (float) Math.toDegrees(Math.atan2(connection.getY(), horizontal));

                ms.pushPose();
                ClientSubLevelAccess subLevel = SableCompanion.INSTANCE.getContainingClient(pos);
                if (subLevel == null) {
                    ms.translate(center.x - camera.x, center.y - camera.y, center.z - camera.z);
                } else {
                    // On a Sable sub-level the chain sits in its plot: draw through the sub-level's pose.
                    // Subtract in doubles first, since plot coordinates are too large for float precision.
                    Pose3dc pose = subLevel.renderPose(partialTick);
                    Vector3dc origin = pose.position();
                    Vector3dc pivot = pose.rotationPoint();
                    Vector3dc scale = pose.scale();
                    ms.translate(origin.x() - camera.x, origin.y() - camera.y, origin.z() - camera.z);
                    ms.mulPose(new Quaternionf(pose.orientation()));
                    ms.scale((float) scale.x(), (float) scale.y(), (float) scale.z());
                    ms.translate(center.x - pivot.x(), center.y - pivot.y(), center.z - pivot.z());
                }
                ms.mulPose(Axis.YP.rotationDegrees(yaw));
                ms.mulPose(Axis.XP.rotationDegrees(-pitch));
                int light = LevelRenderer.getLightColor(level, BlockPos.containing(center));
                mc.getItemRenderer().renderStatic(stack, ItemDisplayContext.FIXED, light, OverlayTexture.NO_OVERLAY,
                    ms, buffer, level, 0);
                ms.popPose();
                drew = true;
            }
        }
        if (drew)
            buffer.endBatch();
    }
}
