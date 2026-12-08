package com.more_recipes.even_more_recipes.millworks.kinetic.client;

import java.util.function.Consumer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.more_recipes.even_more_recipes.millworks.kinetic.ScissorLiftBlock;
import com.more_recipes.even_more_recipes.millworks.kinetic.ScissorLiftBlockEntity;
import com.simibubi.create.content.kinetics.base.ShaftRenderer;
import com.simibubi.create.content.kinetics.base.ShaftVisual;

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
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Scissor Lift's moving parts: the platform plate and {@link #STAGES} stages of crossed arm bars (two pairs, front
 * and back), spread over the current extension. The plate rides on top of the base (its top 2 pixels at rest) and the
 * arms fold between the base top and the plate. Both paths (this renderer with Flywheel off, {@link Visual} with it on)
 * use {@link #transform}, so they draw the same geometry. The shaft through the base is Create's.
 */
public class ScissorLiftRenderer extends ShaftRenderer<ScissorLiftBlockEntity> {

    /** Arm stages stacked over the extension (at 8 blocks each is 2/3 of a block high, shorter than a bar). */
    static final int STAGES = 12;
    /** A bar is 14 pixels long (the bar model). */
    private static final float BAR_LENGTH = 14 / 16f;
    /** Height of the base housing; the arms start here. */
    private static final float BASE_TOP = 14 / 16f;
    /** Distance of each arm pair from the block centre (the bars are 2 pixels deep). */
    private static final float PAIR_OFFSET = 5 / 16f;
    /** Below this height the folded arms are not drawn (they would lie on top of each other). */
    static final float MIN_ARM_HEIGHT = 0.02f;
    /** Plate plus four bars per stage. */
    static final int PARTS = 1 + STAGES * 4;

    public ScissorLiftRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    static PartialModel modelOf(int part) {
        return part == 0 ? MillKineticsClient.SCISSOR_PLATE : MillKineticsClient.SCISSOR_BAR;
    }

    /**
     * Moves {@code ps} (at the block's origin) to where part {@code part} goes at a platform {@code height} above the
     * rest position: the arms lie in the plane across the shaft's axis. The caller pushes and pops.
     */
    static void transform(PoseStack ps, int part, float height, net.minecraft.core.Direction.Axis shaftAxis) {
        ps.translate(.5, .5, .5);
        if (shaftAxis == Direction.Axis.X)
            ps.mulPose(Axis.YP.rotationDegrees(90));
        ps.translate(-.5, -.5, -.5);
        if (part == 0) {
            ps.translate(0, height, 0);
            return;
        }
        int bar = part - 1;
        int stage = bar / 4;
        boolean back = (bar / 2) % 2 == 1;
        boolean mirrored = bar % 2 == 1;
        float stageHeight = height / STAGES;
        float spread = (float) Math.sqrt(BAR_LENGTH * BAR_LENGTH - stageHeight * stageHeight);
        float angle = (float) Math.atan2(stageHeight, spread) * (mirrored ? -1 : 1);
        float centre = BASE_TOP + (stage + .5f) * stageHeight;
        ps.translate(0, centre - .5f, back ? PAIR_OFFSET : -PAIR_OFFSET);
        ps.translate(.5, .5, .5);
        ps.mulPose(Axis.ZP.rotation(angle));
        ps.translate(-.5, -.5, -.5);
    }

    @Override
    protected void renderSafe(ScissorLiftBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer,
                              int light, int overlay) {
        if (VisualizationManager.supportsVisualization(be.getLevel()))
            return;
        super.renderSafe(be, partialTicks, ms, buffer, light, overlay);
        BlockState state = be.getBlockState();
        net.minecraft.core.Direction.Axis axis = state.getValue(ScissorLiftBlock.HORIZONTAL_AXIS);
        float height = be.getPlatformHeight(partialTicks);
        var consumer = buffer.getBuffer(RenderType.cutout());
        for (int part = 0; part < PARTS; part++) {
            if (part > 0 && height < MIN_ARM_HEIGHT)
                break;
            SuperByteBuffer model = CachedBuffers.partial(modelOf(part), state);
            ms.pushPose();
            transform(ms, part, height, axis);
            model.light(light).renderInto(ms, consumer);
            ms.popPose();
        }
    }

    public static class Visual extends ShaftVisual<ScissorLiftBlockEntity> implements SimpleDynamicVisual {

        private final TransformedInstance[] parts = new TransformedInstance[PARTS];
        private final RecyclingPoseStack pose = new RecyclingPoseStack();
        private final net.minecraft.core.Direction.Axis axis;

        public Visual(VisualizationContext context, ScissorLiftBlockEntity be, float partialTick) {
            super(context, be, partialTick);
            axis = blockState.getValue(ScissorLiftBlock.HORIZONTAL_AXIS);
            for (int part = 0; part < PARTS; part++)
                parts[part] = instancerProvider().instancer(InstanceTypes.TRANSFORMED, Models.partial(modelOf(part)))
                    .createInstance();
            animate(partialTick);
        }

        @Override
        public void beginFrame(DynamicVisual.Context ctx) {
            animate(ctx.partialTick());
        }

        private void animate(float partialTick) {
            float height = blockEntity.getPlatformHeight(partialTick);
            for (int part = 0; part < PARTS; part++) {
                if (part > 0 && height < MIN_ARM_HEIGHT) {
                    parts[part].setZeroTransform().setChanged();
                    continue;
                }
                pose.setIdentity();
                pose.pushPose();
                pose.translate(getVisualPosition().getX(), getVisualPosition().getY(), getVisualPosition().getZ());
                transform(pose, part, height, axis);
                parts[part].setTransform(pose).setChanged();
                pose.popPose();
            }
        }

        @Override
        public void updateLight(float partialTick) {
            super.updateLight(partialTick);
            relight(parts);
        }

        @Override
        protected void _delete() {
            super._delete();
            for (TransformedInstance part : parts)
                part.delete();
        }

        @Override
        public void collectCrumblingInstances(Consumer<Instance> consumer) {
            super.collectCrumblingInstances(consumer);
            for (TransformedInstance part : parts)
                consumer.accept(part);
        }
    }
}
