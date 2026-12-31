package com.more_recipes.even_more_recipes.measuring.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.more_recipes.even_more_recipes.measuring.panel.AnnunciatorBlockEntity;
import com.more_recipes.even_more_recipes.measuring.panel.BigDigitDisplayBlockEntity;
import com.more_recipes.even_more_recipes.measuring.panel.InstrumentPanelBlockEntity;
import com.more_recipes.even_more_recipes.measuring.panel.PanelBlock;
import com.more_recipes.even_more_recipes.measuring.panel.PanelBlockEntity;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.createmod.catnip.math.AngleHelper;
import net.createmod.catnip.render.CachedBuffers;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/**
 * The face of every wall panel. Coordinates are the face's own, as in {@link InstrumentRenderer}: the viewer's left is
 * high {@code x}, up is high {@code y}.
 */
public class PanelRenderer extends SafeBlockEntityRenderer<PanelBlockEntity> {

    private static final float PIVOT = 9 / 16f;
    private static final int DARK = 0xFF2A241E;
    private static final int LIGHT = 0xFFF2E9CC;

    private final Font font;

    public PanelRenderer(BlockEntityRendererProvider.Context context) {
        this.font = context.getFont();
    }

    @Override
    public AABB getRenderBoundingBox(PanelBlockEntity be) {
        return be.getRenderBox();
    }

    @Override
    protected void renderSafe(PanelBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer,
                              int light, int overlay) {
        BlockState state = be.getBlockState();
        ms.pushPose();
        ms.translate(.5f, .5f, .5f);
        ms.mulPose(Axis.YP.rotationDegrees(AngleHelper.horizontalAngle(state.getValue(PanelBlock.FACING).getOpposite())));
        ms.translate(-.5f, -.5f, -.5f + PanelBlock.FACE / 16f);
        if (be instanceof InstrumentPanelBlockEntity)
            grid(be, ms, buffer, state, light);
        else if (be instanceof AnnunciatorBlockEntity annunciator)
            lamps(annunciator, ms, buffer, state, light);
        else if (be instanceof BigDigitDisplayBlockEntity display)
            digits(display, ms, buffer, light);
        else {
            var reading = be.reading();
            boolean own = be.showsOwn(); // shows its own reading, not a linked one
            var cell = own ? null : be.cell(0);
            if (own || cell.linked())
                gauge(ms, buffer, state, light, reading.dial(), reading.readout(), own ? "" : cell.label(), be.markers());
            if (own && reading.lamp())
                CachedBuffers.partial(MeasuringClient.LAMP, state).translate(5 / 16f, 13 / 16f, 0)
                    .light(LightTexture.FULL_BRIGHT).renderInto(ms, buffer.getBuffer(RenderType.cutout()));
        }
        ms.popPose();
    }

    /** A full-face dial (or digits only), its value under the pivot and an optional label below that. */
    private void gauge(PoseStack ms, MultiBufferSource buffer, BlockState state, int light, float dial, String readout,
                       String label, float[] marks) {
        if (Float.isNaN(dial)) {
            text(ms, buffer, readout, .5f, 8 / 16f, 1 / 36f, .8f, DARK, light);
        } else {
            for (float mark : marks)
                hand(ms, buffer, MeasuringClient.MARKER, state, light, mark);
            hand(ms, buffer, MeasuringClient.NEEDLE, state, light, Math.max(0, Math.min(1, dial)));
            text(ms, buffer, readout, .5f, 3.6f / 16f, 1 / 64f, .7f, DARK, light);
        }
        text(ms, buffer, label, .5f, 1.3f / 16f, 1 / 96f, .9f, DARK, light);
    }

    private void grid(PanelBlockEntity be, PoseStack ms, MultiBufferSource buffer, BlockState state, int light) {
        for (int slot = 0; slot < be.slots(); slot++) {
            var cell = be.cell(slot);
            if (!cell.linked())
                continue;
            ms.pushPose();
            ms.translate(slot % 2 == 0 ? .5f : 0, slot < 2 ? .5f : 0, 0);
            ms.scale(.5f, .5f, 1);
            gauge(ms, buffer, state, light, cell.dial(), cell.readout(), cell.label(), new float[0]);
            ms.popPose();
        }
    }

    private void lamps(AnnunciatorBlockEntity be, PoseStack ms, MultiBufferSource buffer, BlockState state, int light) {
        boolean phase = be.getLevel() != null && be.getLevel().getGameTime() / 8 % 2 == 0;
        for (int slot = 0; slot < be.slots(); slot++) {
            var cell = be.cell(slot);
            if (!cell.linked())
                continue;
            int column = slot % 2, row = slot / 2;
            boolean lit = cell.on() && (phase || !be.blinking(slot));
            float x = (16 - (column * 8 + 7)) / 16f;
            float y = (16 - (row * 4 + 3)) / 16f;
            if (lit)
                CachedBuffers.partial(MeasuringClient.LAMP, state).translate(x, y, 0)
                    .light(LightTexture.FULL_BRIGHT).renderInto(ms, buffer.getBuffer(RenderType.cutout()));
            ms.pushPose();
            ms.translate(0, 0, -.015f);
            text(ms, buffer, cell.label(), x + 3 / 16f, y + 1.5f / 16f, 1 / 96f, 5.6f / 16f, lit ? DARK : LIGHT,
                lit ? LightTexture.FULL_BRIGHT : light);
            ms.popPose();
        }
    }

    private void digits(BigDigitDisplayBlockEntity be, PoseStack ms, MultiBufferSource buffer, int light) {
        if (be.index() != 0)
            return;
        int width = be.width();
        text(ms, buffer, be.reading().readout(), .5f - (width - 1) / 2f, .5f, 1 / 13f, width - .15f, LIGHT,
            LightTexture.FULL_BRIGHT);
    }

    private static void hand(PoseStack ms, MultiBufferSource buffer, PartialModel part, BlockState state, int light,
                             float position) {
        CachedBuffers.partial(part, state)
            .translate(.5f, PIVOT, 0).rotateZDegrees(-135f + position * 270f).translate(-.5f, -PIVOT, 0)
            .light(light)
            .renderInto(ms, buffer.getBuffer(RenderType.cutout()));
    }

    /** Text centred on ({@code x}, {@code y}); {@code size} is blocks per font pixel, shrunk to fit {@code maxWidth}. */
    private void text(PoseStack ms, MultiBufferSource buffer, String text, float x, float y, float size, float maxWidth,
                      int colour, int light) {
        if (text.isEmpty())
            return;
        float scale = Math.min(size, maxWidth / Math.max(1, font.width(text)));
        ms.pushPose();
        ms.translate(x, y, -.003f);
        ms.scale(-scale, -scale, scale);
        font.drawInBatch(text, -font.width(text) / 2f, -4, colour, false, ms.last().pose(), buffer,
            Font.DisplayMode.POLYGON_OFFSET, 0, light);
        ms.popPose();
    }
}
