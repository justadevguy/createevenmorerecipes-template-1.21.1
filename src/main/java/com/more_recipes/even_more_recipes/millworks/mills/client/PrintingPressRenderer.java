package com.more_recipes.even_more_recipes.millworks.mills.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.more_recipes.even_more_recipes.millworks.mills.PrintingPressBlockEntity;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;

import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.state.BlockState;

/** The Printing Press without Flywheel: the spinning cam, and the platen pressed down while it prints. */
public class PrintingPressRenderer extends KineticBlockEntityRenderer<PrintingPressBlockEntity> {

    /** How far the platen goes down, in blocks. */
    public static final float PLATEN_DROP = 6 / 16f;

    public PrintingPressRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected SuperByteBuffer getRotatedModel(PrintingPressBlockEntity be, BlockState state) {
        return CachedBuffers.partial(MillMachinesClient.CAM, state);
    }

    @Override
    protected void renderSafe(PrintingPressBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer,
                              int light, int overlay) {
        super.renderSafe(be, partialTicks, ms, buffer, light, overlay);
        if (VisualizationManager.supportsVisualization(be.getLevel()))
            return;
        CachedBuffers.partial(MillMachinesClient.PLATEN, be.getBlockState())
            .translate(0, -be.platenPress() * PLATEN_DROP, 0)
            .light(light)
            .renderInto(ms, buffer.getBuffer(RenderType.solid()));
    }
}
