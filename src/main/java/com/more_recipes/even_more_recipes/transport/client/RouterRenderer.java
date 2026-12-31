package com.more_recipes.even_more_recipes.transport.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.more_recipes.even_more_recipes.transport.router.RouterBlockEntity;
import com.simibubi.create.content.logistics.FlapStuffs;
import com.simibubi.create.foundation.blockEntity.renderer.SmartBlockEntityRenderer;
import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;

/** Draws the flap strips of a router when Flywheel is not drawing them (see {@link RouterVisual}). */
public class RouterRenderer extends SmartBlockEntityRenderer<RouterBlockEntity> {
    public RouterRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void renderSafe(RouterBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
        super.renderSafe(be, partialTicks, ms, buffer, light, overlay);
        if (VisualizationManager.supportsVisualization(be.getLevel()))
            return;
        var sides = be.flapSides();
        if (sides.isEmpty())
            return;
        SuperByteBuffer flapBuffer = CachedBuffers.partial(RouterPartials.FLAP, be.getBlockState());
        VertexConsumer vb = buffer.getBuffer(RenderType.solid());
        for (Direction side : sides)
            FlapStuffs.renderFlaps(ms, vb, flapBuffer, RouterPartials.PIVOT, side, be.flapValue(side, partialTicks), 0, light);
    }
}
