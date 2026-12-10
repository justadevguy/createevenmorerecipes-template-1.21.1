package com.more_recipes.even_more_recipes.hardware.wiring.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.more_recipes.even_more_recipes.hardware.wiring.HardwareWiring;
import com.more_recipes.even_more_recipes.hardware.wiring.WirePostBlockEntity;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;

/** Renders catenary wires between linked {@link WirePostBlockEntity} blocks. */
public class WirePostRenderer implements BlockEntityRenderer<WirePostBlockEntity> {

    private static final int SEGMENTS = 8;

    public WirePostRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(WirePostBlockEntity be, float partialTick, PoseStack poseStack,
            MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        if (be.links().isEmpty()) {
            return;
        }
        BlockPos origin = be.getBlockPos();
        boolean redAlloy = be.getBlockState().is(HardwareWiring.RED_ALLOY_WIRE_POST.get());
        boolean lit = be.networkPower() > 0;
        int r = redAlloy ? (lit ? 235 : 150) : (lit ? 225 : 185);
        int g = redAlloy ? (lit ? 45 : 30) : (lit ? 140 : 105);
        int b = redAlloy ? (lit ? 45 : 30) : (lit ? 65 : 55);

        VertexConsumer vc = bufferSource.getBuffer(RenderType.lines());
        PoseStack.Pose pose = poseStack.last();

        for (BlockPos target : be.links()) {
            if (origin.asLong() >= target.asLong()) {
                continue;
            }
            float dx = target.getX() - origin.getX();
            float dy = target.getY() - origin.getY();
            float dz = target.getZ() - origin.getZ();
            float sag = Math.min(1.5f, 0.08f * (float) Math.sqrt(dx * dx + dy * dy + dz * dz));

            float px = 0.5f;
            float py = 0.85f;
            float pz = 0.5f;
            for (int i = 1; i <= SEGMENTS; i++) {
                float t = i / (float) SEGMENTS;
                float nx = 0.5f + dx * t;
                float ny = 0.85f + dy * t - sag * 4.0f * t * (1.0f - t);
                float nz = 0.5f + dz * t;
                float len = (float) Math.sqrt((nx - px) * (nx - px) + (ny - py) * (ny - py) + (nz - pz) * (nz - pz));
                float nrx = len > 0 ? (nx - px) / len : 0;
                float nry = len > 0 ? (ny - py) / len : 1;
                float nrz = len > 0 ? (nz - pz) / len : 0;
                vc.addVertex(pose, px, py, pz).setColor(r, g, b, 255).setNormal(pose, nrx, nry, nrz);
                vc.addVertex(pose, nx, ny, nz).setColor(r, g, b, 255).setNormal(pose, nrx, nry, nrz);
                px = nx;
                py = ny;
                pz = nz;
            }
        }
    }
}
