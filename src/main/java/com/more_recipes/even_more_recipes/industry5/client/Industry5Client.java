package com.more_recipes.even_more_recipes.industry5.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.more_recipes.even_more_recipes.industry5.DropPulleyBlockEntity;
import com.more_recipes.even_more_recipes.industry5.Industry5;
import com.more_recipes.even_more_recipes.workshop.client.SpinningPartRenderer;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** The turning shafts of the Line Shaft and the Drop Pulley (authored along Z), and the pulleys' belt. */
public final class Industry5Client {

    private static final PartialModel SHAFT = SpinningPartRenderer.partial("industry5/line_shaft_spin");
    private static final PartialModel PULLEY = SpinningPartRenderer.partial("industry5/drop_pulley_spin");
    private static final PartialModel BELT = SpinningPartRenderer.partial("industry5/drop_belt");

    private Industry5Client() {}

    /** Must run during client mod construction, before models load. */
    public static void init() {}

    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(Industry5.LINE_SHAFT.type(), context -> new ShaftRenderer<>(context, SHAFT));
        event.registerBlockEntityRenderer(Industry5.DROP_PULLEY.type(), PulleyRenderer::new);
    }

    public static void registerVisuals() {
        SimpleBlockEntityVisualizer.builder(Industry5.LINE_SHAFT.type())
            .factory(SingleAxisRotatingVisual.ofZ(SHAFT)).skipVanillaRender(be -> true).apply();
        // The belt is drawn by the block entity renderer, so that one keeps running beside the visual.
        SimpleBlockEntityVisualizer.builder(Industry5.DROP_PULLEY.type())
            .factory(SingleAxisRotatingVisual.ofZ(PULLEY)).skipVanillaRender(be -> false).apply();
    }

    private static class ShaftRenderer<BE extends KineticBlockEntity> extends KineticBlockEntityRenderer<BE> {
        private final PartialModel part;

        ShaftRenderer(BlockEntityRendererProvider.Context context, PartialModel part) {
            super(context);
            this.part = part;
        }

        @Override
        protected SuperByteBuffer getRotatedModel(BE be, BlockState state) {
            return CachedBuffers.partialFacing(part, state,
                Direction.get(Direction.AxisDirection.POSITIVE, getRotationAxisOf(be)));
        }
    }

    private static class PulleyRenderer extends ShaftRenderer<DropPulleyBlockEntity> {
        PulleyRenderer(BlockEntityRendererProvider.Context context) {
            super(context, PULLEY);
        }

        @Override
        protected void renderSafe(DropPulleyBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer,
                                  int light, int overlay) {
            super.renderSafe(be, partialTicks, ms, buffer, light, overlay);
            // The upper pulley of a pair draws the belt, one block of it at a time.
            if (be.drop() >= 0)
                return;
            Direction facing = Direction.get(Direction.AxisDirection.POSITIVE, getRotationAxisOf(be));
            for (int cell = 0; cell < -be.drop(); cell++) {
                SuperByteBuffer belt = CachedBuffers.partialFacing(BELT, be.getBlockState(), facing);
                belt.translate(0, -cell, 0).light(light).renderInto(ms, buffer.getBuffer(RenderType.solid()));
            }
        }
    }
}
