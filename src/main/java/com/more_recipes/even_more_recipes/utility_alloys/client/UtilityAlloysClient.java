package com.more_recipes.even_more_recipes.utility_alloys.client;

import java.util.List;

import com.more_recipes.even_more_recipes.utility_alloys.hearth.AlloyHearthBlockEntity;
import com.more_recipes.even_more_recipes.utility_alloys.hearth.AlloyHearths;
import com.more_recipes.even_more_recipes.utility_alloys.heater.InductionHeaterBlockEntity;
import com.more_recipes.even_more_recipes.utility_alloys.heater.InductionHeaters;
import com.more_recipes.even_more_recipes.utility_alloys.quench.TemperingBathBlockEntity;
import com.more_recipes.even_more_recipes.utility_alloys.quench.TemperingBaths;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;

import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * Client-side renderers and Flywheel visuals for Utility Alloys machines.
 */
public final class UtilityAlloysClient {

    private UtilityAlloysClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(UtilityAlloysClient::registerRenderers);
        modEventBus.addListener(UtilityAlloysClient::onClientSetup);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(InductionHeaters.INDUCTION_HEATER_BE.get(), ShaftRenderer::new);
        event.registerBlockEntityRenderer(InductionHeaters.COMPRESSED_INDUCTION_HEATER_BE.get(), ShaftRenderer::new);
        event.registerBlockEntityRenderer(TemperingBaths.TEMPERING_BATH_BE.get(), TemperingShaftRenderer::new);
        event.registerBlockEntityRenderer(TemperingBaths.COMPRESSED_TEMPERING_BATH_BE.get(), TemperingShaftRenderer::new);
        event.registerBlockEntityRenderer(AlloyHearths.ALLOY_HEARTH_BE.get(), TopHalfShaftRenderer::new);
        event.registerBlockEntityRenderer(AlloyHearths.COMPRESSED_ALLOY_HEARTH_BE.get(), TopHalfShaftRenderer::new);
    }

    private static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            for (var type : List.of(
                InductionHeaters.INDUCTION_HEATER_BE.get(),
                InductionHeaters.COMPRESSED_INDUCTION_HEATER_BE.get())) {
                SimpleBlockEntityVisualizer.builder(type)
                    .factory(SingleAxisRotatingVisual::shaft)
                    .skipVanillaRender(be -> true)
                    .apply();
            }
            for (var type : List.of(
                TemperingBaths.TEMPERING_BATH_BE.get(),
                TemperingBaths.COMPRESSED_TEMPERING_BATH_BE.get())) {
                SimpleBlockEntityVisualizer.builder(type)
                    .factory(SingleAxisRotatingVisual::shaft)
                    .skipVanillaRender(be -> true)
                    .apply();
            }
            for (var type : List.of(
                AlloyHearths.ALLOY_HEARTH_BE.get(),
                AlloyHearths.COMPRESSED_ALLOY_HEARTH_BE.get())) {
                SimpleBlockEntityVisualizer.builder(type)
                    .factory(SingleAxisRotatingVisual.ofZ(AllPartialModels.SHAFT_HALF))
                    .skipVanillaRender(be -> true)
                    .apply();
            }
        });
    }

    private static class ShaftRenderer extends KineticBlockEntityRenderer<InductionHeaterBlockEntity> {
        ShaftRenderer(BlockEntityRendererProvider.Context context) {
            super(context);
        }

        @Override
        protected SuperByteBuffer getRotatedModel(InductionHeaterBlockEntity be, BlockState state) {
            return CachedBuffers.block(KINETIC_BLOCK, shaft(getRotationAxisOf(be)));
        }
    }

    private static class TemperingShaftRenderer extends KineticBlockEntityRenderer<TemperingBathBlockEntity> {
        TemperingShaftRenderer(BlockEntityRendererProvider.Context context) {
            super(context);
        }

        @Override
        protected SuperByteBuffer getRotatedModel(TemperingBathBlockEntity be, BlockState state) {
            return CachedBuffers.block(KINETIC_BLOCK, shaft(getRotationAxisOf(be)));
        }
    }

    private static class TopHalfShaftRenderer extends KineticBlockEntityRenderer<AlloyHearthBlockEntity> {
        TopHalfShaftRenderer(BlockEntityRendererProvider.Context context) {
            super(context);
        }

        @Override
        protected SuperByteBuffer getRotatedModel(AlloyHearthBlockEntity be, BlockState state) {
            return CachedBuffers.partialFacing(AllPartialModels.SHAFT_HALF, state, Direction.UP);
        }
    }
}
