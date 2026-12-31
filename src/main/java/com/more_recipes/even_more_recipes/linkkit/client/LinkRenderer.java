package com.more_recipes.even_more_recipes.linkkit.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.more_recipes.even_more_recipes.linkkit.LinkEndBlockEntity;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** The hanging line between two ends, drawn by one of them. Also right when the ends are on different Sable contraptions. */
public class LinkRenderer implements BlockEntityRenderer<LinkEndBlockEntity> {

    private static final int SEGMENTS = 16;
    private static final float RADIUS = 0.035f;

    public LinkRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public boolean shouldRenderOffScreen(LinkEndBlockEntity be) {
        return be.drawsLine();
    }

    @Override
    public int getViewDistance() {
        return 128;
    }

    /** The other end's middle, in this end's own coordinates. */
    private static Vec3 target(LinkEndBlockEntity be) {
        BlockPos partner = be.partner();
        return SableCompat.toFrameOf(be.getLevel(), be.getBlockPos(), SableCompat.toGlobal(be.getLevel(), partner, partner.getCenter()));
    }

    @Override
    public AABB getRenderBoundingBox(LinkEndBlockEntity be) {
        AABB own = new AABB(be.getBlockPos());
        return be.getLevel() == null || !be.drawsLine() ? own : own.minmax(new AABB(be.getBlockPos().getCenter(), target(be))).inflate(2);
    }

    @Override
    public void render(LinkEndBlockEntity be, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        if (be.getLevel() == null || !be.drawsLine())
            return;
        BlockPos pos = be.getBlockPos();
        Vec3 from = new Vec3(0.5, 0.5, 0.5);
        Vec3 to = target(be).subtract(pos.getX(), pos.getY(), pos.getZ());
        double sag = Math.min(2.0, 0.25 + from.distanceTo(to) * 0.05);
        Matrix4f matrix = poseStack.last().pose();
        VertexConsumer consumer = buffer.getBuffer(RenderType.leash());
        int colour = be.spec().colour();
        Vec3 previous = from;
        for (int i = 1; i <= SEGMENTS; i++) {
            double t = i / (double) SEGMENTS;
            Vec3 next = from.lerp(to, t).add(0, -sag * 4 * t * (1 - t), 0);
            Vec3 middle = previous.lerp(next, 0.5);
            int light = LevelRenderer.getLightColor(be.getLevel(), pos.offset(Mth.floor(middle.x), Mth.floor(middle.y), Mth.floor(middle.z)));
            segment(consumer, matrix, previous, next, colour, i % 2 == 0 ? 0.8f : 1f, light);
            previous = next;
        }
    }

    private static void segment(VertexConsumer consumer, Matrix4f matrix, Vec3 a, Vec3 b, int colour, float shade, int light) {
        Vector3f dir = b.subtract(a).toVector3f();
        if (dir.lengthSquared() < 1.0E-6f)
            return;
        dir.normalize();
        Vector3f side = new Vector3f(dir).cross(0, 1, 0);
        if (side.lengthSquared() < 1.0E-4f)
            side.set(1, 0, 0);
        side.normalize().mul(RADIUS);
        Vector3f up = new Vector3f(dir).cross(side).normalize().mul(RADIUS);
        for (Vector3f off : new Vector3f[] {side, up}) {
            vertex(consumer, matrix, a, off, 1, colour, shade, light);
            vertex(consumer, matrix, b, off, 1, colour, shade, light);
            vertex(consumer, matrix, b, off, -1, colour, shade, light);
            vertex(consumer, matrix, a, off, -1, colour, shade, light);
        }
    }

    private static void vertex(VertexConsumer consumer, Matrix4f matrix, Vec3 p, Vector3f off, int sign, int colour, float shade, int light) {
        consumer.addVertex(matrix, (float) p.x + off.x * sign, (float) p.y + off.y * sign, (float) p.z + off.z * sign)
            .setColor((colour >> 16 & 255) / 255f * shade, (colour >> 8 & 255) / 255f * shade, (colour & 255) / 255f * shade, 1f).setLight(light);
    }
}
