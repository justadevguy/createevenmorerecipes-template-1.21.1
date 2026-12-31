package com.more_recipes.even_more_recipes.travel.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.more_recipes.even_more_recipes.travel.rope.RopeLine;
import com.more_recipes.even_more_recipes.travel.rope.RopewayDriveBlockEntity;
import com.simibubi.create.content.kinetics.base.ShaftRenderer;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** The shaft, plus every car of the line that has no rider. */
public class RopewayDriveRenderer extends ShaftRenderer<RopewayDriveBlockEntity> {

    private final ItemRenderer items;

    public RopewayDriveRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
        items = context.getItemRenderer();
    }

    @Override
    protected void renderSafe(RopewayDriveBlockEntity station, float partialTicks, PoseStack pose, MultiBufferSource buffers,
            int light, int overlay) {
        super.renderSafe(station, partialTicks, pose, buffers, light, overlay);
        RopeLine line = station.line();
        if (line == null || station.cars() == 0)
            return;
        Vec3 corner = Vec3.atLowerCornerOf(station.getBlockPos());
        double partial = station.cableSpeed() * partialTicks;
        for (int car = 0; car < station.cars(); car++) {
            if (station.occupied(car))
                continue;
            double s = station.carPosition(car, partial);
            Vec3 point = line.point(s);
            int lit = LevelRenderer.getLightColor(station.getLevel(), BlockPos.containing(point.add(0, -1, 0)));
            pose.pushPose();
            pose.translate(point.x - corner.x, point.y - corner.y - 1, point.z - corner.z);
            Vec3 heading = line.heading(s);
            drawCar(items, station.carriers(), station.cargo(car), heading, pose, buffers, lit, station.getLevel());
            pose.popPose();
        }
    }

    /** A car's item model is 2 blocks across, its middle 1 block under the cable, where {@code pose} stands. */
    static void drawCar(ItemRenderer items, ItemStack carrier, ItemStack load, Vec3 heading, PoseStack pose,
            MultiBufferSource buffers, int light, Level level) {
        pose.mulPose(Axis.YP.rotationDegrees((float) Math.toDegrees(Math.atan2(heading.x, heading.z))));
        pose.pushPose();
        // The "fixed" display of a block model halves it.
        pose.scale(4, 4, 4);
        items.renderStatic(carrier, ItemDisplayContext.FIXED, light, OverlayTexture.NO_OVERLAY, pose, buffers, level, 0);
        pose.popPose();
        if (!load.isEmpty()) {
            pose.translate(0, -0.45, 0);
            items.renderStatic(load, ItemDisplayContext.FIXED, light, OverlayTexture.NO_OVERLAY, pose, buffers, level, 0);
        }
    }

    @Override
    public boolean shouldRenderOffScreen(RopewayDriveBlockEntity station) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 128;
    }

    @Override
    public AABB getRenderBoundingBox(RopewayDriveBlockEntity station) {
        AABB box = new AABB(station.getBlockPos());
        if (station.line() != null)
            for (BlockPos node : station.line().nodes())
                box = box.minmax(new AABB(node));
        return box.inflate(3);
    }
}
