package com.more_recipes.even_more_recipes.fluids2.floodlight.client;

import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.more_recipes.even_more_recipes.fluids2.floodlight.FloodlightBlock;
import com.more_recipes.even_more_recipes.fluids2.floodlight.FloodlightBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;

/**
 * The beam of a lit Xenon Floodlight: two translucent cones, {@value #LENGTH} blocks long, drawn in the block's own pose (so it
 * follows a Sable sub-level) with the lightning render type. No light blocks are placed; the beam is only visual.
 */
public class FloodlightRenderer implements BlockEntityRenderer<FloodlightBlockEntity> {

    public static final int LENGTH = 12;
    private static final int SEGMENTS = 8;

    public FloodlightRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(FloodlightBlockEntity be, float partialTick, PoseStack ps, MultiBufferSource buffer, int light, int overlay) {
        if (!be.getBlockState().getValue(FloodlightBlock.LIT))
            return;
        Direction facing = be.getBlockState().getValue(FloodlightBlock.FACING);
        ps.pushPose();
        ps.translate(0.5, 0.5, 0.5);
        ps.mulPose(new Quaternionf().rotationTo(new Vector3f(0, 1, 0),
            new Vector3f(facing.getStepX(), facing.getStepY(), facing.getStepZ())));
        VertexConsumer vc = buffer.getBuffer(RenderType.lightning());
        Matrix4f m = ps.last().pose();
        cone(vc, m, 0.32f, 0.5f, 0.2f, 70);
        cone(vc, m, 0.28f, 2.6f, 0.08f, 38);
        ps.popPose();
    }

    /** One cone along +Y from the lens (y = 0.5) to {@value #LENGTH} blocks out, both windings so culling cannot hide it. */
    private static void cone(VertexConsumer vc, Matrix4f m, float r0, float r1, float fade, int alpha) {
        float y0 = 0.5f, y1 = y0 + LENGTH;
        for (int i = 0; i < SEGMENTS; i++) {
            double a0 = Math.PI * 2 * i / SEGMENTS, a1 = Math.PI * 2 * (i + 1) / SEGMENTS;
            float x00 = (float) Math.cos(a0) * r0, z00 = (float) Math.sin(a0) * r0;
            float x01 = (float) Math.cos(a1) * r0, z01 = (float) Math.sin(a1) * r0;
            float x10 = (float) Math.cos(a0) * r1, z10 = (float) Math.sin(a0) * r1;
            float x11 = (float) Math.cos(a1) * r1, z11 = (float) Math.sin(a1) * r1;
            for (int side = 0; side < 2; side++) {
                float[][] q = side == 0
                    ? new float[][] {{x00, y0, z00, alpha}, {x01, y0, z01, alpha}, {x11, y1, z11, 0}, {x10, y1, z10, 0}}
                    : new float[][] {{x10, y1, z10, 0}, {x11, y1, z11, 0}, {x01, y0, z01, alpha}, {x00, y0, z00, alpha}};
                for (float[] v : q)
                    vc.addVertex(m, v[0], v[1], v[2]).setColor(168, 184, 255, (int) v[3]);
            }
        }
    }

    @Override
    public AABB getRenderBoundingBox(FloodlightBlockEntity be) {
        Direction f = be.getBlockState().getValue(FloodlightBlock.FACING);
        AABB box = new AABB(be.getBlockPos()).inflate(3);
        return box.minmax(box.move(f.getStepX() * LENGTH, f.getStepY() * LENGTH, f.getStepZ() * LENGTH));
    }

    @Override
    public boolean shouldRenderOffScreen(FloodlightBlockEntity be) {
        return true;
    }
}
