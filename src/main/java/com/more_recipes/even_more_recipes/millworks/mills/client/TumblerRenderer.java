package com.more_recipes.even_more_recipes.millworks.mills.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.more_recipes.even_more_recipes.millworks.mills.TumblerBlockEntity;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;

import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import net.createmod.catnip.render.CachedBuffers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.block.state.BlockState;

/** The Tumbler's drum without Flywheel: turning about the X axis (the shaft below drives it through gears inside). */
public class TumblerRenderer extends KineticBlockEntityRenderer<TumblerBlockEntity> {

    public TumblerRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void renderSafe(TumblerBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer,
                              int light, int overlay) {
        if (VisualizationManager.supportsVisualization(be.getLevel()))
            return;
        BlockState state = be.getBlockState();
        kineticRotationTransform(CachedBuffers.partial(MillMachinesClient.DRUM, state), be, Axis.X,
            getAngleForBe(be, be.getBlockPos(), Axis.X), light)
            .renderInto(ms, buffer.getBuffer(getRenderType(be, state)));
    }
}
