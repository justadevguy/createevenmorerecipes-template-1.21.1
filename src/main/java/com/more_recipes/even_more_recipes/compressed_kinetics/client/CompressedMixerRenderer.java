package com.more_recipes.even_more_recipes.compressed_kinetics.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.content.kinetics.mixer.MechanicalMixerBlockEntity;

import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

/** Create's MechanicalMixerRenderer with the recoloured pole and whisk (used when Flywheel is off). */
public class CompressedMixerRenderer extends KineticBlockEntityRenderer<MechanicalMixerBlockEntity> {

    public CompressedMixerRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public boolean shouldRenderOffScreen(MechanicalMixerBlockEntity be) {
        return true;
    }

    @Override
    protected void renderSafe(MechanicalMixerBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer,
                              int light, int overlay) {
        if (VisualizationManager.supportsVisualization(be.getLevel()))
            return;

        BlockState blockState = be.getBlockState();
        VertexConsumer vb = buffer.getBuffer(RenderType.solid());
        SuperByteBuffer cog = CachedBuffers.partial(AllPartialModels.SHAFTLESS_COGWHEEL, blockState);
        standardKineticRotationTransform(cog, be, light).renderInto(ms, vb);

        float headOffset = be.getRenderedHeadOffset(partialTicks);
        float speed = be.getRenderedHeadRotationSpeed(partialTicks);
        float time = AnimationTickHolder.getRenderTime(be.getLevel());
        float angle = ((time * speed * 6 / 10f) % 360) / 180 * (float) Math.PI;

        CachedBuffers.partial(CompressedKineticPartials.MIXER_POLE, blockState)
            .translate(0, -headOffset, 0)
            .light(light)
            .renderInto(ms, vb);

        CachedBuffers.partial(CompressedKineticPartials.MIXER_HEAD, blockState)
            .rotateCentered(angle, Direction.UP)
            .translate(0, -headOffset, 0)
            .light(light)
            .renderInto(ms, buffer.getBuffer(RenderType.cutoutMipped()));
    }
}
