package com.more_recipes.even_more_recipes.fluids.hose.client;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.more_recipes.even_more_recipes.fluids.hose.HoseReelBlockEntity;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Draws the hose of a linked pair as a sagging black rope (a catenary approximated by a parabola): {@value #SEGMENTS}
 * segments, each two crossed flat ribbons so it reads as round from any side. Only the reel that
 * {@link HoseReelBlockEntity#drawsHose()} draws it, so it is drawn once.
 */
public class HoseReelRenderer implements BlockEntityRenderer<HoseReelBlockEntity> {

    private static final int SEGMENTS = 16;
    private static final float RADIUS = 0.035f;

    public HoseReelRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public boolean shouldRenderOffScreen(HoseReelBlockEntity be) {
        return true;
    }

    @Override
    public AABB getRenderBoundingBox(HoseReelBlockEntity be) {
        return be.getRenderBoundingBox();
    }

    @Override
    public void render(HoseReelBlockEntity be, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight, int packedOverlay) {
        if (be.getLevel() == null || !be.drawsHose())
            return;
        BlockPos partnerPos = be.partner();
        if (partnerPos == null || !(be.getLevel().getBlockEntity(partnerPos) instanceof HoseReelBlockEntity partner))
            return;
        Vec3 from = anchor(be, BlockPos.ZERO);
        Vec3 to = anchor(partner, partnerPos.subtract(be.getBlockPos()));
        double length = from.distanceTo(to);
        double sag = Math.min(2.0, 0.25 + length * 0.12);

        Matrix4f matrix = poseStack.last().pose();
        VertexConsumer consumer = buffer.getBuffer(RenderType.leash());
        Vec3 previous = from;
        for (int i = 1; i <= SEGMENTS; i++) {
            double t = i / (double) SEGMENTS;
            Vec3 next = from.lerp(to, t).add(0, -sag * 4 * t * (1 - t), 0);
            BlockPos at = be.getBlockPos().offset((int) Math.floor((previous.x + next.x) / 2),
                (int) Math.floor((previous.y + next.y) / 2), (int) Math.floor((previous.z + next.z) / 2));
            int light = LevelRenderer.getLightColor(be.getLevel(), at);
            float shade = i % 2 == 0 ? 0.07f : 0.11f;
            segment(consumer, matrix, previous, next, shade, light);
            previous = next;
        }
    }

    /** Where the hose leaves a reel: just out from the drum on the side away from the block it is attached to. */
    private static Vec3 anchor(HoseReelBlockEntity reel, BlockPos offset) {
        Direction away = reel.facing().getOpposite();
        return new Vec3(offset.getX() + 0.5 + away.getStepX() * 0.15, offset.getY() + 0.5 + away.getStepY() * 0.15,
            offset.getZ() + 0.5 + away.getStepZ() * 0.15);
    }

    private static void segment(VertexConsumer consumer, Matrix4f matrix, Vec3 a, Vec3 b, float shade, int light) {
        Vector3f dir = new Vector3f((float) (b.x - a.x), (float) (b.y - a.y), (float) (b.z - a.z));
        if (dir.lengthSquared() < 1.0E-6f)
            return;
        dir.normalize();
        Vector3f side = new Vector3f(dir).cross(0, 1, 0);
        if (side.lengthSquared() < 1.0E-4f)
            side.set(1, 0, 0);
        side.normalize().mul(RADIUS);
        Vector3f up = new Vector3f(dir).cross(side).normalize().mul(RADIUS);
        ribbon(consumer, matrix, a, b, side, shade, light);
        ribbon(consumer, matrix, a, b, up, shade, light);
    }

    private static void ribbon(VertexConsumer consumer, Matrix4f matrix, Vec3 a, Vec3 b, Vector3f off, float shade, int light) {
        vertex(consumer, matrix, a, off, 1, shade, light);
        vertex(consumer, matrix, b, off, 1, shade, light);
        vertex(consumer, matrix, b, off, -1, shade, light);
        vertex(consumer, matrix, a, off, -1, shade, light);
    }

    private static void vertex(VertexConsumer consumer, Matrix4f matrix, Vec3 p, Vector3f off, float sign, float shade, int light) {
        consumer.addVertex(matrix, (float) p.x + off.x * sign, (float) p.y + off.y * sign, (float) p.z + off.z * sign)
            .setColor(shade, shade, shade + 0.01f, 1f).setLight(light);
    }
}
