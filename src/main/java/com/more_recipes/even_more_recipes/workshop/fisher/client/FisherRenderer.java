package com.more_recipes.even_more_recipes.workshop.fisher.client;

import java.util.function.Consumer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.more_recipes.even_more_recipes.util.BackShaftRenderer;
import com.more_recipes.even_more_recipes.workshop.fisher.FisherBlock;
import com.more_recipes.even_more_recipes.workshop.fisher.FisherBlockEntity;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityVisual;
import com.simibubi.create.content.kinetics.base.RotatingInstance;
import com.simibubi.create.foundation.render.AllInstanceTypes;

import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visual.DynamicVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import dev.engine_room.flywheel.lib.model.Models;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.util.RecyclingPoseStack;
import dev.engine_room.flywheel.lib.visual.SimpleDynamicVisual;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Fisher's spool and line. The spool partial (a drum with a shaft stub toward SOUTH) is turned to the shaft side and
 * spun by Create's kinetic renderer ({@link BackShaftRenderer}). The line hangs straight down from the frame into the
 * pool and its net bobs: the line's length follows the shaft angle, one dip per turn. Both paths, the renderer when
 * Flywheel is off and the {@link Visual} when it is on, apply the same transforms.
 */
public class FisherRenderer extends BackShaftRenderer<FisherBlockEntity> {

    /** Where the line leaves the frame, in blocks above the block's bottom. */
    private static final float LINE_TOP = 5 / 16f;
    /** Shortest and longest the line hangs below the frame, in blocks. */
    private static final float LINE_MIN = .55f;
    private static final float LINE_MAX = 1.25f;

    public FisherRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    static boolean compressed(BlockState state) {
        return state.getBlock() instanceof FisherBlock block && block.isCompressed();
    }

    static PartialModel spool(BlockState state) {
        return compressed(state) ? FisherClient.COMPRESSED_SPOOL : FisherClient.SPOOL;
    }

    static PartialModel line(BlockState state) {
        return compressed(state) ? FisherClient.COMPRESSED_LINE : FisherClient.LINE;
    }

    static PartialModel net(BlockState state) {
        return compressed(state) ? FisherClient.COMPRESSED_NET : FisherClient.NET;
    }

    /** How far the line hangs below the frame, in blocks, from the shaft angle. */
    static float length(FisherBlockEntity be) {
        float angle = KineticBlockEntityRenderer.getAngleForBe(be, be.getBlockPos(), be.shaftSide().getAxis());
        return LINE_MIN + (LINE_MAX - LINE_MIN) * (1 + (float) Math.sin(angle)) / 2;
    }

    @Override
    protected SuperByteBuffer getRotatedModel(FisherBlockEntity be, BlockState state) {
        return CachedBuffers.partialFacing(spool(state), state, be.shaftSide());
    }

    @Override
    protected void renderSafe(FisherBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer, int light,
                              int overlay) {
        super.renderSafe(be, partialTicks, ms, buffer, light, overlay);
        if (VisualizationManager.supportsVisualization(be.getLevel()))
            return;
        BlockState state = be.getBlockState();
        float length = length(be);
        var consumer = buffer.getBuffer(RenderType.cutout());

        // The line's partial is one block tall, its top at the model's y = 1: squash it to the length, top at LINE_TOP.
        CachedBuffers.partial(line(state), state)
            .translate(0, LINE_TOP, 0).scale(1, length, 1).translate(0, -1, 0)
            .light(light).renderInto(ms, consumer);
        CachedBuffers.partial(net(state), state)
            .translate(0, LINE_TOP - length, 0)
            .light(light).renderInto(ms, consumer);
    }

    public static class Visual extends KineticBlockEntityVisual<FisherBlockEntity> implements SimpleDynamicVisual {

        private final RotatingInstance spool;
        private final TransformedInstance line;
        private final TransformedInstance net;
        private final RecyclingPoseStack pose = new RecyclingPoseStack();

        public Visual(VisualizationContext context, FisherBlockEntity be, float partialTick) {
            super(context, be, partialTick);
            BlockState state = be.getBlockState();
            spool = instancerProvider().instancer(AllInstanceTypes.ROTATING, Models.partial(spool(state)))
                .createInstance()
                .rotateToFace(Direction.SOUTH, be.shaftSide())
                .setup(be)
                .setPosition(getVisualPosition());
            spool.setChanged();
            line = instancerProvider().instancer(InstanceTypes.TRANSFORMED, Models.partial(line(state))).createInstance();
            net = instancerProvider().instancer(InstanceTypes.TRANSFORMED, Models.partial(net(state))).createInstance();
            animate();
        }

        @Override
        public void beginFrame(DynamicVisual.Context ctx) {
            animate();
        }

        private void animate() {
            float length = length(blockEntity);
            pose.setIdentity();
            pose.pushPose();
            pose.translate(getVisualPosition().getX(), getVisualPosition().getY(), getVisualPosition().getZ());
            pose.pushPose();
            pose.translate(0, LINE_TOP, 0);
            pose.scale(1, length, 1);
            pose.translate(0, -1, 0);
            line.setTransform(pose).setChanged();
            pose.popPose();
            pose.translate(0, LINE_TOP - length, 0);
            net.setTransform(pose).setChanged();
            pose.popPose();
        }

        @Override
        public void update(float partialTick) {
            spool.setup(blockEntity).setChanged();
        }

        @Override
        public void updateLight(float partialTick) {
            relight(spool, line, net);
        }

        @Override
        protected void _delete() {
            spool.delete();
            line.delete();
            net.delete();
        }

        @Override
        public void collectCrumblingInstances(Consumer<Instance> consumer) {
            consumer.accept(spool);
            consumer.accept(line);
            consumer.accept(net);
        }
    }
}
