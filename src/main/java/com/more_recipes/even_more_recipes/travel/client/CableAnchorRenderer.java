package com.more_recipes.even_more_recipes.travel.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.more_recipes.even_more_recipes.travel.zip.CableAnchorBlockEntity;
import com.more_recipes.even_more_recipes.travel.zip.CableMath;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Each anchor draws its half of every cable, up to the middle of the span. */
public class CableAnchorRenderer<T extends CableAnchorBlockEntity> implements BlockEntityRenderer<T> {

    private static final ResourceLocation ROPE = texture("rope_cable");
    private static final ResourceLocation STEEL = texture("steel_cable");

    private static ResourceLocation texture(String name) {
        return ResourceLocation.fromNamespaceAndPath("createevenmorerecipes", "textures/block/travel/" + name + ".png");
    }

    public CableAnchorRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(T anchor, float partialTick, PoseStack pose, MultiBufferSource buffers,
            int light, int overlay) {
        BlockPos from = anchor.getBlockPos();
        Vec3 corner = Vec3.atLowerCornerOf(from);
        for (CableAnchorBlockEntity.Link link : anchor.links()) {
            BlockPos to = from.offset(link.offset());
            VertexConsumer consumer = buffers.getBuffer(RenderType.entityCutoutNoCull(link.steel() ? STEEL : ROPE));
            double half = link.steel() ? 0.04 : 0.055;
            int pieces = Math.max(2, (int) Math.ceil(CableMath.length(from, to) / 2));
            Vec3 previous = CableMath.point(from, to, link.steel(), 0);
            for (int i = 1; i <= pieces; i++) {
                Vec3 next = CableMath.point(from, to, link.steel(), 0.5 * i / pieces);
                int lit = LevelRenderer.getLightColor(anchor.getLevel(), BlockPos.containing(next));
                Vec3 along = next.subtract(previous);
                Vec3 side = along.cross(new Vec3(0, 1, 0));
                side = (side.lengthSqr() < 1.0E-6 ? new Vec3(1, 0, 0) : side.normalize()).scale(half);
                Vec3 up = side.cross(along).normalize().scale(half);
                // Two crossed strips, so the cable is visible from every side.
                quad(consumer, pose, previous.subtract(corner), next.subtract(corner), side, (float) along.length(), lit);
                quad(consumer, pose, previous.subtract(corner), next.subtract(corner), up, (float) along.length(), lit);
                previous = next;
            }
        }
    }

    private static void quad(VertexConsumer consumer, PoseStack pose, Vec3 a, Vec3 b, Vec3 width, float length, int light) {
        vertex(consumer, pose, a.add(width), 0, 0, light);
        vertex(consumer, pose, b.add(width), length, 0, light);
        vertex(consumer, pose, b.subtract(width), length, 1, light);
        vertex(consumer, pose, a.subtract(width), 0, 1, light);
    }

    private static void vertex(VertexConsumer consumer, PoseStack pose, Vec3 at, float u, float v, int light) {
        consumer.addVertex(pose.last(), (float) at.x, (float) at.y, (float) at.z)
            .setColor(-1)
            .setUv(u, v)
            .setOverlay(OverlayTexture.NO_OVERLAY)
            .setLight(light)
            .setNormal(pose.last(), 0, 1, 0);
    }

    @Override
    public boolean shouldRenderOffScreen(T anchor) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 128;
    }

    @Override
    public AABB getRenderBoundingBox(T anchor) {
        AABB box = new AABB(anchor.getBlockPos());
        for (CableAnchorBlockEntity.Link link : anchor.links()) {
            BlockPos offset = link.offset();
            box = box.minmax(new AABB(anchor.getBlockPos())
                .move(offset.getX() / 2.0, offset.getY() / 2.0, offset.getZ() / 2.0));
        }
        return box.inflate(1);
    }
}
