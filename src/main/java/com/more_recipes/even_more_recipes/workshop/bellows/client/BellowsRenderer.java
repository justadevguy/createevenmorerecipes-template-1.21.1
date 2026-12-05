package com.more_recipes.even_more_recipes.workshop.bellows.client;

import java.util.function.Consumer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.more_recipes.even_more_recipes.util.BackShaftRenderer;
import com.more_recipes.even_more_recipes.workshop.bellows.BellowsBlockEntity;
import com.simibubi.create.AllPartialModels;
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
import dev.engine_room.flywheel.lib.util.RecyclingPoseStack;
import dev.engine_room.flywheel.lib.visual.SimpleDynamicVisual;
import net.createmod.catnip.math.AngleHelper;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Bellows's pumping. The model faces SOUTH (like the Packager Drive's): a back plate on the shaft, the leather
 * body in the middle and the head with the nozzle at the front. Once per shaft turn the head slides {@link #STROKE}
 * blocks towards the back and the body squashes to match, then they spring out again.
 * <p>
 * Both paths apply the same local-space transforms: the {@link Visual} when Flywheel is on, and the renderer
 * (Create's kinetic renderer plus the two partials) when it is off.
 */
public class BellowsRenderer extends BackShaftRenderer<BellowsBlockEntity> {

    /** How far the head travels, in blocks (4 pixels). */
    public static final float STROKE = 4 / 16f;
    /** Where the back plate ends and the body starts, in blocks from the back of the block (model z). */
    private static final float BODY_START = 5 / 16f;
    /** Length of the body at rest, in blocks. */
    private static final float BODY_LENGTH = 8 / 16f;

    public BellowsRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    /** 0 (fully out) to 1 (fully pressed) from the shaft angle: one stroke per turn. */
    static float press(BellowsBlockEntity be) {
        float angle = KineticBlockEntityRenderer.getAngleForBe(be, be.getBlockPos(), be.facing().getAxis());
        return (1 - (float) Math.cos(angle)) / 2;
    }

    /** Rotates the model (facing south) to the Bellows's facing, about the block centre, as CachedBuffers.partialFacing does. */
    static void faceTo(PoseStack pose, Direction facing) {
        pose.translate(.5, .5, .5);
        pose.mulPose(Axis.YP.rotationDegrees(AngleHelper.horizontalAngle(facing)));
        pose.mulPose(Axis.XP.rotationDegrees(AngleHelper.verticalAngle(facing)));
        pose.translate(-.5, -.5, -.5);
    }

    @Override
    protected void renderSafe(BellowsBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer, int light,
                              int overlay) {
        super.renderSafe(be, partialTicks, ms, buffer, light, overlay);
        if (VisualizationManager.supportsVisualization(be.getLevel()))
            return;
        BlockState state = be.getBlockState();
        Direction facing = be.facing();
        float d = press(be) * STROKE;
        float k = (BODY_LENGTH - d) / BODY_LENGTH;
        var consumer = buffer.getBuffer(RenderType.cutout());

        SuperByteBuffer body = CachedBuffers.partial(BellowsClient.BODY, state);
        body.center().rotateYDegrees(AngleHelper.horizontalAngle(facing)).rotateXDegrees(AngleHelper.verticalAngle(facing))
            .uncenter().translate(0, 0, BODY_START).scale(1, 1, k).translate(0, 0, -BODY_START)
            .light(light).renderInto(ms, consumer);

        SuperByteBuffer head = CachedBuffers.partial(BellowsClient.HEAD, state);
        head.center().rotateYDegrees(AngleHelper.horizontalAngle(facing)).rotateXDegrees(AngleHelper.verticalAngle(facing))
            .uncenter().translate(0, 0, -d)
            .light(light).renderInto(ms, consumer);
    }

    public static class Visual extends KineticBlockEntityVisual<BellowsBlockEntity> implements SimpleDynamicVisual {

        private final RotatingInstance shaft;
        private final TransformedInstance body;
        private final TransformedInstance head;
        private final RecyclingPoseStack pose = new RecyclingPoseStack();

        public Visual(VisualizationContext context, BellowsBlockEntity be, float partialTick) {
            super(context, be, partialTick);
            Direction facing = be.facing();
            shaft = instancerProvider().instancer(AllInstanceTypes.ROTATING, Models.partial(AllPartialModels.SHAFT_HALF))
                .createInstance()
                .rotateToFace(Direction.SOUTH, facing.getOpposite())
                .setup(be)
                .setPosition(getVisualPosition());
            shaft.setChanged();
            body = instancerProvider().instancer(InstanceTypes.TRANSFORMED, Models.partial(BellowsClient.BODY)).createInstance();
            head = instancerProvider().instancer(InstanceTypes.TRANSFORMED, Models.partial(BellowsClient.HEAD)).createInstance();
            animate(partialTick);
        }

        @Override
        public void beginFrame(DynamicVisual.Context ctx) {
            animate(ctx.partialTick());
        }

        private void animate(float partialTick) {
            Direction facing = blockEntity.facing();
            float d = press(blockEntity) * STROKE;
            float k = (BODY_LENGTH - d) / BODY_LENGTH;

            pose.setIdentity();
            pose.pushPose();
            pose.translate(getVisualPosition().getX(), getVisualPosition().getY(), getVisualPosition().getZ());
            faceTo(pose, facing);
            pose.pushPose();
            pose.translate(0, 0, BODY_START);
            pose.scale(1, 1, k);
            pose.translate(0, 0, -BODY_START);
            body.setTransform(pose).setChanged();
            pose.popPose();
            pose.translate(0, 0, -d);
            head.setTransform(pose).setChanged();
            pose.popPose();
        }

        @Override
        public void update(float partialTick) {
            shaft.setup(blockEntity).setChanged();
        }

        @Override
        public void updateLight(float partialTick) {
            relight(shaft, body, head);
        }

        @Override
        protected void _delete() {
            shaft.delete();
            body.delete();
            head.delete();
        }

        @Override
        public void collectCrumblingInstances(Consumer<Instance> consumer) {
            consumer.accept(shaft);
            consumer.accept(body);
            consumer.accept(head);
        }
    }
}
