package com.more_recipes.even_more_recipes.measuring.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.more_recipes.even_more_recipes.measuring.InstrumentBlock;
import com.more_recipes.even_more_recipes.measuring.InstrumentBlockEntity;
import com.simibubi.create.content.kinetics.base.ShaftRenderer;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.createmod.catnip.math.AngleHelper;
import net.createmod.catnip.render.CachedBuffers;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The shared face renderer of the kinetic instruments: the shaft, then on each free face around it the needle (and
 * a switch's threshold marks) and the digits. A dial sweeps 270 degrees, its pivot 9 pixels up the face; the digits
 * sit under it, or fill the middle of a face without a needle.
 */
public class InstrumentRenderer extends ShaftRenderer<InstrumentBlockEntity> {

    private static final float PIVOT = 9 / 16f;
    private static final int DIGITS = 0xFF2A241E;
    private static final int DIGITS_LIGHT = 0xFFF2E9CC;

    private final Font font;

    public InstrumentRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
        this.font = context.getFont();
    }

    @Override
    protected void renderSafe(InstrumentBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer,
                              int light, int overlay) {
        super.renderSafe(be, partialTicks, ms, buffer, light, overlay); // the shaft (skipped when Flywheel draws it)
        BlockState state = be.getBlockState();
        var level = be.getLevel();
        if (level == null)
            return;
        var reading = be.reading();
        boolean dial = !Float.isNaN(reading.dial());
        for (Direction face : Direction.values()) {
            if (face.getAxis() == state.getValue(InstrumentBlock.AXIS)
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
            if (dial) {
                for (float mark : be.markers())
                    hand(ms, buffer, MeasuringClient.MARKER, state, faceLight, mark);
                hand(ms, buffer, MeasuringClient.NEEDLE, state, faceLight, be.needle(partialTicks));
                text(ms, buffer, reading.readout(), 3.6f / 16f, 1 / 64f, DIGITS, faceLight);
            } else {
                String[] rows = reading.readout().split("\n");
                for (int i = 0; i < rows.length; i++) {
                    float y = rows.length == 1 ? 8 / 16f : (10.5f - 5 * i) / 16f;
                    text(ms, buffer, rows[i], y, rows.length == 1 ? 1 / 36f : 1 / 56f, DIGITS_LIGHT, faceLight);
                }
            }
            ms.popPose();
        }
    }

    /** A needle or mark, turned {@code position} (0..1) of the way from 135 degrees left of up to 135 right. */
    private static void hand(PoseStack ms, MultiBufferSource buffer, PartialModel part, BlockState state, int light,
                             float position) {
        CachedBuffers.partial(part, state)
            .translate(.5f, PIVOT, 0).rotateZDegrees(-135f + position * 270f).translate(-.5f, -PIVOT, 0)
            .light(light)
            .renderInto(ms, buffer.getBuffer(RenderType.cutout()));
    }

    /** Centred text on the face at height {@code y}; {@code size} is blocks per font pixel, shrunk to fit. */
    private void text(PoseStack ms, MultiBufferSource buffer, String text, float y, float size, int colour, int light) {
        if (text.isEmpty())
            return;
        int width = font.width(text);
        float scale = Math.min(size, .7f / Math.max(1, width));
        ms.pushPose();
        ms.translate(.5f, y, -.003f);
        ms.scale(-scale, -scale, scale);
        font.drawInBatch(text, -width / 2f, -4, colour, false, ms.last().pose(), buffer, Font.DisplayMode.POLYGON_OFFSET,
            0, light);
        ms.popPose();
    }
}
