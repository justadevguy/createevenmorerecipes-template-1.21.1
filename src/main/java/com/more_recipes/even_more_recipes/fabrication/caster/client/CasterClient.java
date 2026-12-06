package com.more_recipes.even_more_recipes.fabrication.caster.client;

import java.util.function.Consumer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.more_recipes.even_more_recipes.fabrication.caster.DieCasterBlockEntity;
import com.more_recipes.even_more_recipes.fabrication.caster.DieCasters;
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
 * The Die Caster's moving parts: Create's half shaft sticking out of the top (spinning) and the two-part die with its
 * injection plunger, a partial that closes onto the mould once per turn of the shaft while the caster runs. Both paths
 * apply the same transforms: the {@link Renderer} when Flywheel is off, the {@link Visual} when it is on.
 */
public final class CasterClient {

    public static final PartialModel DIE = SpinningPartRenderer.partial("die_caster/die");
    /** How far the die drops, in blocks. */
    private static final float DROP = 3 / 16f;

    private CasterClient() {}

    /** From the client mod constructor (via {@code FabricationClient.init}): partials must exist before models load. */
    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(CasterClient::registerRenderers);
        modEventBus.addListener(CasterClient::registerVisuals);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(DieCasters.DIE_CASTER.type().get(), Renderer::new);
    }

    private static void registerVisuals(FMLClientSetupEvent event) {
        SimpleBlockEntityVisualizer.builder(DieCasters.DIE_CASTER.type().get())
            .factory(Visual::new)
            .skipVanillaRender(be -> true)
            .apply();
    }

    /** How far the die is down, in blocks: rests open unless the caster runs, then closes and opens once per shaft turn. */
    static float drop(DieCasterBlockEntity be) {
        if (be.clientState() != WorkshopMachineBlockEntity.State.RUNNING)
            return 0;
        float angle = KineticBlockEntityRenderer.getAngleForBe(be, be.getBlockPos(), Direction.Axis.Y);
        float t = (1 + (float) Math.sin(angle)) / 2;
        return DROP * t * t * (3 - 2 * t);
    }

    public static class Renderer extends KineticBlockEntityRenderer<DieCasterBlockEntity> {

        public Renderer(BlockEntityRendererProvider.Context context) {
            super(context);
        }

        @Override
        protected SuperByteBuffer getRotatedModel(DieCasterBlockEntity be, BlockState state) {
            return CachedBuffers.partialFacing(AllPartialModels.SHAFT_HALF, state, Direction.UP);
        }

        @Override
        protected void renderSafe(DieCasterBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer,
                                  int light, int overlay) {
            super.renderSafe(be, partialTicks, ms, buffer, light, overlay);
            if (VisualizationManager.supportsVisualization(be.getLevel()))
                return;
            CachedBuffers.partial(DIE, be.getBlockState())
                .translate(0, -drop(be), 0)
                .light(light)
                .renderInto(ms, buffer.getBuffer(RenderType.solid()));
        }
    }

    public static class Visual extends KineticBlockEntityVisual<DieCasterBlockEntity> implements SimpleDynamicVisual {

        private final RotatingInstance shaft;
        private final TransformedInstance die;

        public Visual(VisualizationContext context, DieCasterBlockEntity be, float partialTick) {
            super(context, be, partialTick);
            shaft = instancerProvider().instancer(AllInstanceTypes.ROTATING, Models.partial(AllPartialModels.SHAFT_HALF))
                .createInstance()
                .rotateToFace(Direction.SOUTH, rotationAxis())
                .setup(be)
                .setPosition(getVisualPosition());
            shaft.setChanged();
            die = instancerProvider().instancer(InstanceTypes.TRANSFORMED, Models.partial(DIE)).createInstance();
            animate();
        }

        @Override
        public void beginFrame(DynamicVisual.Context ctx) {
            animate();
        }

        private void animate() {
            die.setIdentityTransform()
                .translate(getVisualPosition().getX(), getVisualPosition().getY() - drop(blockEntity), getVisualPosition().getZ())
                .setChanged();
        }

        @Override
        public void update(float partialTick) {
            shaft.setup(blockEntity).setChanged();
        }

        @Override
        public void updateLight(float partialTick) {
            relight(shaft, die);
        }

        @Override
        protected void _delete() {
            shaft.delete();
            die.delete();
        }

        @Override
        public void collectCrumblingInstances(Consumer<Instance> consumer) {
            consumer.accept(shaft);
            consumer.accept(die);
        }
    }
}
