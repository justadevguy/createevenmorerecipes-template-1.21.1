package com.more_recipes.even_more_recipes.quartz.citrine.tower.client;

import org.joml.Quaternionf;

import com.mojang.blaze3d.vertex.PoseStack;
import com.more_recipes.even_more_recipes.quartz.citrine.tower.HeliostatBlockEntity;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;

import net.createmod.catnip.render.CachedBuffers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Draws the Heliostat's mirror, tilted so that its normal bisects the direction to the sun and the direction to the
 * Solar Receiver (what a real heliostat does: the reflected ray then lands on the receiver). Without a receiver, or
 * with the sky blocked, or while the sun is below the horizon, the mirror lies flat.
 * <p>
 * The sun direction is the vanilla one (in the world frame) and the receiver is a block in the same frame as the
 * heliostat; on a rotated Sable sub-level the sun would need the sub-level's pose, which is not applied (the mirror
 * still aims at the receiver correctly only for an unrotated frame).
 */
public class HeliostatRenderer extends SafeBlockEntityRenderer<HeliostatBlockEntity> {

    /** Height of the mirror's pivot in the block, in blocks (the panel's middle, 11.5 pixels). */
    private static final double PIVOT_Y = 11.5 / 16.0;

    public HeliostatRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    protected void renderSafe(HeliostatBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer,
                              int light, int overlay) {
        Vec3 normal = normal(be, partialTicks);
        ms.pushPose();
        ms.translate(0.5, PIVOT_Y, 0.5);
        ms.mulPose(new Quaternionf().rotationTo(0, 1, 0, (float) normal.x, (float) normal.y, (float) normal.z));
        ms.translate(-0.5, -PIVOT_Y, -0.5);
        CachedBuffers.partial(SolarTowerClient.MIRROR, be.getBlockState())
            .light(light)
            .renderInto(ms, buffer.getBuffer(RenderType.cutoutMipped()));
        ms.popPose();
    }

    /** The mirror's unit normal. */
    private static Vec3 normal(HeliostatBlockEntity be, float partialTicks) {
        BlockPos target = be.target();
        if (target == null || be.getLevel() == null)
            return new Vec3(0, 1, 0);
        // Vanilla: the sun is at (-sin a, cos a, 0) with a = timeOfDay * 2 pi (timeOfDay 0 is noon).
        double angle = be.getLevel().getTimeOfDay(partialTicks) * (Math.PI * 2);
        Vec3 sun = new Vec3(-Math.sin(angle), Math.cos(angle), 0);
        if (sun.y < 0.05)
            return new Vec3(0, 1, 0);
        BlockPos pos = be.getBlockPos();
        Vec3 toReceiver = new Vec3(target.getX() + 0.5 - (pos.getX() + 0.5), target.getY() + 1.0 - (pos.getY() + PIVOT_Y),
            target.getZ() + 0.5 - (pos.getZ() + 0.5));
        if (toReceiver.lengthSqr() < 1.0e-6)
            return new Vec3(0, 1, 0);
        Vec3 sum = sun.normalize().add(toReceiver.normalize());
        return sum.lengthSqr() < 1.0e-6 ? new Vec3(0, 1, 0) : sum.normalize();
    }

    @Override
    public AABB getRenderBoundingBox(HeliostatBlockEntity be) {
        // The tilted panel reaches a little over the block's top and sides.
        return new AABB(be.getBlockPos()).inflate(0.5);
    }
}
