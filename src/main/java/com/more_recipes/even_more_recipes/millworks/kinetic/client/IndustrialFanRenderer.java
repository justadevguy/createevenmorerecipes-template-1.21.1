package com.more_recipes.even_more_recipes.millworks.kinetic.client;

import static net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING;

import java.util.function.Consumer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.more_recipes.even_more_recipes.millworks.kinetic.IndustrialFanBlockEntity;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityVisual;
import com.simibubi.create.content.kinetics.base.RotatingInstance;
import com.simibubi.create.foundation.render.AllInstanceTypes;

import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import dev.engine_room.flywheel.lib.model.Models;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;

/** Create's Encased Fan renderer and visual (copied) with the Industrial Fan's steel blades. */
public class IndustrialFanRenderer extends KineticBlockEntityRenderer<IndustrialFanBlockEntity> {

    public IndustrialFanRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    /** Create's blade speed: five times the shaft's, clamped. */
    static float bladeSpeed(float speed) {
        speed *= 5;
        if (speed > 0)
            speed = Mth.clamp(speed, 80, 64 * 20);
        if (speed < 0)
            speed = Mth.clamp(speed, -64 * 20, -80);
        return speed;
    }

    @Override
    protected void renderSafe(IndustrialFanBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer,
                              int light, int overlay) {
        if (VisualizationManager.supportsVisualization(be.getLevel()))
            return;

        Direction direction = be.getBlockState().getValue(FACING);
        VertexConsumer vb = buffer.getBuffer(RenderType.cutoutMipped());

        int lightBehind = LevelRenderer.getLightColor(be.getLevel(), be.getBlockPos().relative(direction.getOpposite()));
        int lightInFront = LevelRenderer.getLightColor(be.getLevel(), be.getBlockPos().relative(direction));

        SuperByteBuffer shaftHalf =
            CachedBuffers.partialFacing(AllPartialModels.SHAFT_HALF, be.getBlockState(), direction.getOpposite());
        SuperByteBuffer fanInner =
            CachedBuffers.partialFacing(MillKineticsClient.INDUSTRIAL_FAN_BLADES, be.getBlockState(), direction.getOpposite());

        float time = AnimationTickHolder.getRenderTime(be.getLevel());
        float angle = (time * bladeSpeed(be.getSpeed()) * 3 / 10f) % 360;
        angle = angle / 180f * (float) Math.PI;

        standardKineticRotationTransform(shaftHalf, be, lightBehind).renderInto(ms, vb);
        kineticRotationTransform(fanInner, be, direction.getAxis(), angle, lightInFront).renderInto(ms, vb);
    }

    public static class Visual extends KineticBlockEntityVisual<IndustrialFanBlockEntity> {

        private final RotatingInstance shaft;
        private final RotatingInstance fan;
        private final Direction direction;
        private final Direction opposite;

        public Visual(VisualizationContext context, IndustrialFanBlockEntity blockEntity, float partialTick) {
            super(context, blockEntity, partialTick);
            direction = blockState.getValue(FACING);
            opposite = direction.getOpposite();
            shaft = instancerProvider().instancer(AllInstanceTypes.ROTATING, Models.partial(AllPartialModels.SHAFT_HALF))
                .createInstance();
            fan = instancerProvider().instancer(AllInstanceTypes.ROTATING, Models.partial(MillKineticsClient.INDUSTRIAL_FAN_BLADES))
                .createInstance();
            shaft.setup(blockEntity)
                .setPosition(getVisualPosition())
                .rotateToFace(Direction.SOUTH, opposite)
                .setChanged();
            fan.setup(blockEntity, bladeSpeed(blockEntity.getSpeed()))
                .setPosition(getVisualPosition())
                .rotateToFace(Direction.SOUTH, opposite)
                .setChanged();
        }

        @Override
        public void update(float pt) {
            shaft.setup(blockEntity).setChanged();
            fan.setup(blockEntity, bladeSpeed(blockEntity.getSpeed())).setChanged();
        }

        @Override
        public void updateLight(float partialTick) {
            BlockPos behind = pos.relative(opposite);
            relight(behind, shaft);
            BlockPos inFront = pos.relative(direction);
            relight(inFront, fan);
        }

        @Override
        protected void _delete() {
            shaft.delete();
            fan.delete();
        }

        @Override
        public void collectCrumblingInstances(Consumer<Instance> consumer) {
            consumer.accept(shaft);
            consumer.accept(fan);
        }
    }
}
