package com.more_recipes.even_more_recipes.kinetic.wireless.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.content.redstone.link.LinkRenderer;

import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Draws the frequency items on the deck (Create's {@link LinkRenderer}, as on a Redstone Link), and, with Flywheel
 * off, the shaft through the casing and the antenna spinning about Y at the block's speed.
 */
public class WirelessRenderer<T extends KineticBlockEntity> extends KineticBlockEntityRenderer<T> {

    private final PartialModel antenna;

    public WirelessRenderer(BlockEntityRendererProvider.Context context, PartialModel antenna) {
        super(context);
        this.antenna = antenna;
    }

    @Override
    protected void renderSafe(T be, float partialTicks, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
        LinkRenderer.renderOnBlockEntity(be, partialTicks, ms, buffer, light, overlay);
        if (VisualizationManager.supportsVisualization(be.getLevel()))
            return;
        BlockState state = be.getBlockState();
        Axis axis = getRotationAxisOf(be);
        renderRotatingBuffer(be, CachedBuffers.block(KINETIC_BLOCK, shaft(axis)), ms, buffer.getBuffer(RenderType.solid()), light);
        SuperByteBuffer mast = CachedBuffers.partial(antenna, state);
        kineticRotationTransform(mast, be, Axis.Y, getAngleForBe(be, be.getBlockPos(), Axis.Y), light)
            .renderInto(ms, buffer.getBuffer(RenderType.cutoutMipped()));
    }
}
