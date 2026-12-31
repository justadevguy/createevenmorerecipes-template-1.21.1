package com.more_recipes.even_more_recipes.frontier.glassworks.client;

import com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines;
import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringRenderer;
import net.minecraft.client.renderer.MultiBufferSource;

import com.more_recipes.even_more_recipes.frontier.glassworks.Glassworks;
import com.more_recipes.even_more_recipes.frontier.glassworks.GlassworksBlockEntity;
import com.more_recipes.even_more_recipes.workshop.client.SpinningPartRenderer;
import com.simibubi.create.content.kinetics.base.HorizontalAxisKineticBlock;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * The Glassworks's moving part: the shaft through the furnace with the glass-blowing pipes on it (a wheel of four
 * pipes with a glowing gather on each), one partial spinning about the block's horizontal axis. The partial is modelled
 * along Z (like Create's half shaft): the renderer turns it to the block's axis, the visual does so with
 * {@code ofZ}. Create's kinetic renderer draws nothing when Flywheel is on, so both are registered.
 */
public final class GlassworksClient {

    public static final PartialModel WHEEL = SpinningPartRenderer.partial("glassworks/wheel");
    public static final PartialModel COMPRESSED_WHEEL = SpinningPartRenderer.partial("compressed_glassworks/wheel");
    public static final PartialModel SUPER_WHEEL = SpinningPartRenderer.partial("supercompressed_glassworks/wheel");

    private GlassworksClient() {}

    /** From the client mod constructor (via {@code FrontierClient.init}): partials must exist before models load. */
    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(GlassworksClient::registerRenderers);
        modEventBus.addListener(GlassworksClient::registerVisuals);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(Glassworks.GLASSWORKS.type().get(), context -> new Renderer(context, WHEEL));
        event.registerBlockEntityRenderer(Glassworks.COMPRESSED_GLASSWORKS.type().get(), context -> new Renderer(context, COMPRESSED_WHEEL));
        event.registerBlockEntityRenderer(SupercompressedMachines.GLASSWORKS.type().get(), context -> new Renderer(context, SUPER_WHEEL));
    }

    private static void registerVisuals(FMLClientSetupEvent event) {
        visual(Glassworks.GLASSWORKS.type().get(), WHEEL);
        visual(Glassworks.COMPRESSED_GLASSWORKS.type().get(), COMPRESSED_WHEEL);
        visual(SupercompressedMachines.GLASSWORKS.type().get(), SUPER_WHEEL);
    }

    private static void visual(BlockEntityType<GlassworksBlockEntity> type, PartialModel part) {
        SimpleBlockEntityVisualizer.builder(type)
            .factory(SingleAxisRotatingVisual.ofZ(part))
            .skipVanillaRender(be -> false) // the filter item is drawn by the renderer; Create's kinetic part stops with Flywheel on
            .apply();
    }

    /** Flywheel off: the partial turned to the block's axis, spun by Create's kinetic transform. */
    private static class Renderer extends KineticBlockEntityRenderer<GlassworksBlockEntity> {

        private final PartialModel part;

        Renderer(BlockEntityRendererProvider.Context context, PartialModel part) {
            super(context);
            this.part = part;
        }

        @Override
        protected SuperByteBuffer getRotatedModel(GlassworksBlockEntity be, BlockState state) {
            Direction facing = Direction.get(AxisDirection.POSITIVE, state.getValue(HorizontalAxisKineticBlock.HORIZONTAL_AXIS));
            return CachedBuffers.partialFacing(part, state, facing);
        }

        @Override
        protected void renderSafe(GlassworksBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer,
                                  int light, int overlay) {
            FilteringRenderer.renderOnBlockEntity(be, partialTicks, ms, buffer, light, overlay);
            super.renderSafe(be, partialTicks, ms, buffer, light, overlay);
        }
    }
}
