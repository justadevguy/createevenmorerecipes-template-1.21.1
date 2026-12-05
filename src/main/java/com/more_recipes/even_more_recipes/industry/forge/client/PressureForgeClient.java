package com.more_recipes.even_more_recipes.industry.forge.client;

import java.util.function.Consumer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.more_recipes.even_more_recipes.industry.forge.PressureForgeBlockEntity;
import com.more_recipes.even_more_recipes.industry.forge.PressureForges;
import com.more_recipes.even_more_recipes.workshop.client.SpinningPartRenderer;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityVisual;
import com.simibubi.create.content.kinetics.base.RotatingInstance;
import com.simibubi.create.foundation.render.AllInstanceTypes;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;

import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visual.DynamicVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import dev.engine_room.flywheel.lib.model.Models;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.visual.SimpleDynamicVisual;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * The Pressure Forge's moving parts: Create's half shaft sticking out of the top (spinning) and the hammer, a partial
 * that slams down once per turn of the shaft while the forge runs. Both paths apply the same transforms: the
 * {@link Renderer} when Flywheel is off, the {@link Visual} when it is on.
 */
public final class PressureForgeClient {

    public static final PartialModel HAMMER = SpinningPartRenderer.partial("pressure_forge/hammer");
    /** How far the hammer drops, in blocks. */
    private static final float DROP = 4 / 16f;

    private PressureForgeClient() {}

    /** From the client mod constructor (via {@code IndustryClient.init}): partials must exist before models load. */
    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(PressureForgeClient::registerRenderers);
        modEventBus.addListener(PressureForgeClient::registerVisuals);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(PressureForges.PRESSURE_FORGE.type().get(), Renderer::new);
    }

    private static void registerVisuals(FMLClientSetupEvent event) {
        SimpleBlockEntityVisualizer.builder(PressureForges.PRESSURE_FORGE.type().get())
            .factory(Visual::new)
            .skipVanillaRender(be -> true)
            .apply();
    }

    /** How far the hammer is down, in blocks: rests up unless the forge runs, then follows the shaft angle (a slam per turn). */
    static float drop(PressureForgeBlockEntity be) {
        if (be.clientState() != WorkshopMachineBlockEntity.State.RUNNING)
            return 0;
        float angle = KineticBlockEntityRenderer.getAngleForBe(be, be.getBlockPos(), Direction.Axis.Y);
        float t = (1 + (float) Math.sin(angle)) / 2;
        return DROP * t * t * t;
    }

    public static class Renderer extends KineticBlockEntityRenderer<PressureForgeBlockEntity> {

        public Renderer(BlockEntityRendererProvider.Context context) {
            super(context);
        }

        @Override
        protected SuperByteBuffer getRotatedModel(PressureForgeBlockEntity be, BlockState state) {
            return CachedBuffers.partialFacing(AllPartialModels.SHAFT_HALF, state, Direction.UP);
        }

        @Override
        protected void renderSafe(PressureForgeBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer,
                                  int light, int overlay) {
            super.renderSafe(be, partialTicks, ms, buffer, light, overlay);
            if (VisualizationManager.supportsVisualization(be.getLevel()))
                return;
            CachedBuffers.partial(HAMMER, be.getBlockState())
                .translate(0, -drop(be), 0)
                .light(light)
                .renderInto(ms, buffer.getBuffer(RenderType.solid()));
        }
    }

    public static class Visual extends KineticBlockEntityVisual<PressureForgeBlockEntity> implements SimpleDynamicVisual {

        private final RotatingInstance shaft;
        private final TransformedInstance hammer;

        public Visual(VisualizationContext context, PressureForgeBlockEntity be, float partialTick) {
            super(context, be, partialTick);
            shaft = instancerProvider().instancer(AllInstanceTypes.ROTATING, Models.partial(AllPartialModels.SHAFT_HALF))
                .createInstance()
                .rotateToFace(Direction.SOUTH, rotationAxis())
                .setup(be)
                .setPosition(getVisualPosition());
            shaft.setChanged();
            hammer = instancerProvider().instancer(InstanceTypes.TRANSFORMED, Models.partial(HAMMER)).createInstance();
            animate();
        }

        @Override
        public void beginFrame(DynamicVisual.Context ctx) {
            animate();
        }

        private void animate() {
            hammer.setIdentityTransform()
                .translate(getVisualPosition().getX(), getVisualPosition().getY() - drop(blockEntity), getVisualPosition().getZ())
                .setChanged();
        }

        @Override
        public void update(float partialTick) {
            shaft.setup(blockEntity).setChanged();
        }

        @Override
        public void updateLight(float partialTick) {
            relight(shaft, hammer);
        }

        @Override
        protected void _delete() {
            shaft.delete();
            hammer.delete();
        }

        @Override
        public void collectCrumblingInstances(Consumer<Instance> consumer) {
            consumer.accept(shaft);
            consumer.accept(hammer);
        }
    }
}
