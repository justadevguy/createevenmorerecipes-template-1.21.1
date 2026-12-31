package com.more_recipes.even_more_recipes.measuring.client;

import com.more_recipes.even_more_recipes.measuring.flow.FlowGateBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;

import net.createmod.catnip.math.AngleHelper;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;

/** The two rows of digits on the four side faces of a flow gate. */
public class FlowGateRenderer extends SafeBlockEntityRenderer<FlowGateBlockEntity> {

    private static final int DIGITS = 0xFFF2E9CC;

    private final Font font;

    public FlowGateRenderer(BlockEntityRendererProvider.Context context) {
        this.font = context.getFont();
    }

    @Override
    protected void renderSafe(FlowGateBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer,
                              int light, int overlay) {
        var level = be.getLevel();
        if (level == null)
            return;
        BlockState state = be.getBlockState();
        String[] rows = be.reading().readout().split("\n");
        for (Direction face : Direction.values()) {
            if (face.getAxis() == state.getValue(DirectionalBlock.FACING).getAxis()
                || !Block.shouldRenderFace(state, level, be.getBlockPos(), face, be.getBlockPos().relative(face)))
                continue;
            int faceLight = LevelRenderer.getLightColor(level, be.getBlockPos().relative(face));
            ms.pushPose();
            ms.translate(.5f, .5f, .5f);
            if (face.getAxis().isHorizontal())
                ms.mulPose(Axis.YP.rotationDegrees(AngleHelper.horizontalAngle(face.getOpposite())));
            else
                ms.mulPose(Axis.XP.rotationDegrees(face == Direction.UP ? 90 : -90));
            ms.translate(-.5f, -.5f, -.5f);
            for (int i = 0; i < rows.length; i++) {
                int width = Math.max(1, font.width(rows[i]));
                float scale = Math.min(1 / 48f, .7f / width);
                ms.pushPose();
                ms.translate(.5f, (10f - 4 * i) / 16f, -.003f);
                ms.scale(-scale, -scale, scale);
                font.drawInBatch(rows[i], -width / 2f, -4, DIGITS, false, ms.last().pose(), buffer,
                    Font.DisplayMode.POLYGON_OFFSET, 0, faceLight);
                ms.popPose();
            }
            ms.popPose();
        }
    }
}
