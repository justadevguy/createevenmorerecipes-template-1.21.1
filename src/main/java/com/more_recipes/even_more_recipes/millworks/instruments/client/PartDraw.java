package com.more_recipes.even_more_recipes.millworks.instruments.client;

import com.mojang.blaze3d.vertex.PoseStack;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.createmod.catnip.math.AngleHelper;
import net.createmod.catnip.render.CachedBuffers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

/** Draws a partial model of a wall or pedestal instrument: turned to the block's facing, optionally rotated about a pivot. */
final class PartDraw {

    /**
     * Draws {@code part} (modelled facing NORTH) for a block facing {@code facing}, rotated {@code degrees} clockwise as seen
     * from the front about the point ({@code pivotX}, {@code pivotY}) of the front face, in pixels.
     */
    static void front(PoseStack ms, MultiBufferSource buffer, PartialModel part, BlockState state, int light, Direction facing,
                      float pivotX, float pivotY, float degrees) {
        CachedBuffers.partial(part, state)
            .center().rotateYDegrees(AngleHelper.horizontalAngle(facing.getOpposite())).uncenter()
            .translate(pivotX / 16f, pivotY / 16f, 0).rotateZDegrees(degrees).translate(-pivotX / 16f, -pivotY / 16f, 0)
            .light(light)
            .renderInto(ms, buffer.getBuffer(RenderType.cutout()));
    }

    private PartDraw() {}
}
