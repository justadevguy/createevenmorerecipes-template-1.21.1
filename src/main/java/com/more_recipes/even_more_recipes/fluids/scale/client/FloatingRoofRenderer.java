package com.more_recipes.even_more_recipes.fluids.scale.client;

import com.more_recipes.even_more_recipes.util.tower.FluidTowerBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** A yellow band around a Floating-Roof Tank at the height of its roof, so the level reads from outside. */
public class FloatingRoofRenderer implements BlockEntityRenderer<FluidTowerBlockEntity> {

    private static final float THICK = 0.125f;
    private static final float OUT = 0.04f;

    public FloatingRoofRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(FluidTowerBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffers,
                       int light, int overlay) {
        if (!be.isController() || be.getLevel() == null)
            return;
        float width = be.getWidth();
        float y = Math.max(0, Math.min(1, be.fillRatio())) * (be.getHeight() - THICK);
        BlockState band = Blocks.YELLOW_CONCRETE.defaultBlockState();
        float span = width + 2 * OUT;
        slab(ms, buffers, light, overlay, band, -OUT, y, -OUT, span, OUT);
        slab(ms, buffers, light, overlay, band, -OUT, y, width, span, OUT);
        slab(ms, buffers, light, overlay, band, -OUT, y, 0, OUT, width);
        slab(ms, buffers, light, overlay, band, width, y, 0, OUT, width);
    }

    private static void slab(PoseStack ms, MultiBufferSource buffers, int light, int overlay, BlockState state,
                             float x, float y, float z, float dx, float dz) {
        ms.pushPose();
        ms.translate(x, y, z);
        ms.scale(dx, THICK, dz);
        Minecraft.getInstance().getBlockRenderer().renderSingleBlock(state, ms, buffers, light, overlay);
        ms.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(FluidTowerBlockEntity be) {
        return new AABB(be.getBlockPos()).expandTowards(be.getWidth() - 1, be.getHeight() - 1, be.getWidth() - 1)
            .inflate(OUT);
    }
}
