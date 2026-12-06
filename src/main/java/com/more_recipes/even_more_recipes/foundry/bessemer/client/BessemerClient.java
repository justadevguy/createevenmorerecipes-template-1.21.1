package com.more_recipes.even_more_recipes.foundry.bessemer.client;

import java.util.function.Consumer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.more_recipes.even_more_recipes.foundry.bessemer.BessemerConverterBlock;
import com.more_recipes.even_more_recipes.foundry.bessemer.BessemerConverterBlockEntity;
import com.more_recipes.even_more_recipes.foundry.bessemer.BessemerConverters;
import com.more_recipes.even_more_recipes.workshop.client.SpinningPartRenderer;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;

import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visual.DynamicVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import dev.engine_room.flywheel.lib.model.Models;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.util.RecyclingPoseStack;
import dev.engine_room.flywheel.lib.visual.AbstractBlockEntityVisual;
import dev.engine_room.flywheel.lib.visual.SimpleDynamicVisual;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.createmod.catnip.math.AngleHelper;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * The Bessemer Converter's vessel: the block model is only the trunnion stand, the pear-shaped vessel is the partial
 * {@code bessemer_converter/vessel}. It stands upright while blowing and tips about the trunnion axis (the horizontal
 * axis perpendicular to FACING) towards FACING for {@link BessemerConverterBlockEntity#POUR_TOTAL_TICKS} ticks after a
 * blow finishes. The model is built facing SOUTH (as the Bellows's), pivoting about the block centre. Both paths apply
 * the same transforms: the renderer when Flywheel is off, the {@link Visual} when it is on.
 */
public final class BessemerClient {

    public static final PartialModel VESSEL = SpinningPartRenderer.partial("bessemer_converter/vessel");

    private BessemerClient() {}

    /** From {@code FoundryClient.init}: loading the class creates the partial, and the renderer and visual are registered. */
    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(BessemerClient::registerRenderers);
        modEventBus.addListener(BessemerClient::registerVisuals);
    }

    private static void registerVisuals(FMLClientSetupEvent event) {
        SimpleBlockEntityVisualizer.builder(BessemerConverters.CONVERTER.type().get())
            .factory(Visual::new)
            .skipVanillaRender(be -> true)
            .apply();
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(BessemerConverters.CONVERTER.type().get(), VesselRenderer::new);
    }

    public static class VesselRenderer extends SafeBlockEntityRenderer<BessemerConverterBlockEntity> {

        public VesselRenderer(BlockEntityRendererProvider.Context context) {}

        @Override
        protected void renderSafe(BessemerConverterBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer,
                                  int light, int overlay) {
            if (VisualizationManager.supportsVisualization(be.getLevel()))
                return;
            Direction facing = be.getBlockState().getValue(BessemerConverterBlock.FACING);
            CachedBuffers.partial(VESSEL, be.getBlockState())
                .center()
                .rotateYDegrees(AngleHelper.horizontalAngle(facing))
                .rotateXDegrees(be.tiltDegrees(partialTicks))
                .uncenter()
                .light(light)
                .renderInto(ms, buffer.getBuffer(RenderType.cutout()));
        }
    }

    public static class Visual extends AbstractBlockEntityVisual<BessemerConverterBlockEntity> implements SimpleDynamicVisual {

        private final TransformedInstance vessel;
        private final RecyclingPoseStack pose = new RecyclingPoseStack();
        private float lastTilt = Float.NaN;

        public Visual(VisualizationContext context, BessemerConverterBlockEntity be, float partialTick) {
            super(context, be, partialTick);
            vessel = instancerProvider().instancer(InstanceTypes.TRANSFORMED, Models.partial(VESSEL)).createInstance();
            animate(partialTick);
        }

        @Override
        public void beginFrame(DynamicVisual.Context ctx) {
            animate(ctx.partialTick());
        }

        private void animate(float partialTick) {
            float tilt = blockEntity.tiltDegrees(partialTick);
            if (tilt == lastTilt)
                return;
            lastTilt = tilt;
            Direction facing = blockEntity.getBlockState().getValue(BessemerConverterBlock.FACING);
            pose.setIdentity();
            pose.pushPose();
            pose.translate(getVisualPosition().getX(), getVisualPosition().getY(), getVisualPosition().getZ());
            pose.translate(.5, .5, .5);
            pose.mulPose(Axis.YP.rotationDegrees(AngleHelper.horizontalAngle(facing)));
            pose.mulPose(Axis.XP.rotationDegrees(tilt));
            pose.translate(-.5, -.5, -.5);
            vessel.setTransform(pose).setChanged();
            pose.popPose();
        }

        @Override
        public void updateLight(float partialTick) {
            relight(vessel);
        }

        @Override
        protected void _delete() {
            vessel.delete();
        }

        @Override
        public void collectCrumblingInstances(Consumer<Instance> consumer) {
            consumer.accept(vessel);
        }
    }
}
