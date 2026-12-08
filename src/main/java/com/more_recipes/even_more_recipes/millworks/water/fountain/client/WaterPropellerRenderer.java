package com.more_recipes.even_more_recipes.millworks.water.fountain.client;

import java.util.function.Consumer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.more_recipes.even_more_recipes.millworks.water.fountain.WaterPropellerBlockEntity;
import com.more_recipes.even_more_recipes.util.BackShaftRenderer;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityVisual;
import com.simibubi.create.content.kinetics.base.RotatingInstance;
import com.simibubi.create.foundation.render.AllInstanceTypes;

import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import dev.engine_room.flywheel.lib.model.Models;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;

/**
 * The Water Propeller's moving parts: the half shaft out of the back (from {@link BackShaftRenderer}) and the blades at
 * the front, both turning about the facing axis. The renderer draws them when Flywheel is off, {@link Visual} when on.
 */
public class WaterPropellerRenderer extends BackShaftRenderer<WaterPropellerBlockEntity> {

    public WaterPropellerRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void renderSafe(WaterPropellerBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer,
                              int light, int overlay) {
        super.renderSafe(be, partialTicks, ms, buffer, light, overlay);
        if (VisualizationManager.supportsVisualization(be.getLevel()))
            return;
        Direction facing = be.facing();
        SuperByteBuffer blades = CachedBuffers.partialFacing(FountainWorksClient.BLADES, be.getBlockState(), facing);
        standardKineticRotationTransform(blades, be, light).renderInto(ms, buffer.getBuffer(RenderType.cutout()));
    }

    public static class Visual extends KineticBlockEntityVisual<WaterPropellerBlockEntity> {

        private final RotatingInstance shaft;
        private final RotatingInstance blades;

        public Visual(VisualizationContext context, WaterPropellerBlockEntity be, float partialTick) {
            super(context, be, partialTick);
            Direction facing = be.facing();
            shaft = instancerProvider().instancer(AllInstanceTypes.ROTATING, Models.partial(AllPartialModels.SHAFT_HALF))
                .createInstance()
                .rotateToFace(Direction.SOUTH, facing.getOpposite())
                .setup(be)
                .setPosition(getVisualPosition());
            blades = instancerProvider().instancer(AllInstanceTypes.ROTATING, Models.partial(FountainWorksClient.BLADES))
                .createInstance()
                .rotateToFace(Direction.SOUTH, facing)
                .setup(be)
                .setPosition(getVisualPosition());
            shaft.setChanged();
            blades.setChanged();
        }

        @Override
        public void update(float partialTick) {
            shaft.setup(blockEntity).setChanged();
            blades.setup(blockEntity).setChanged();
        }

        @Override
        public void updateLight(float partialTick) {
            relight(shaft, blades);
        }

        @Override
        protected void _delete() {
            shaft.delete();
            blades.delete();
        }

        @Override
        public void collectCrumblingInstances(Consumer<Instance> consumer) {
            consumer.accept(shaft);
            consumer.accept(blades);
        }
    }
}
