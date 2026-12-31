package com.more_recipes.even_more_recipes.fluids2.brewing.client;

import com.more_recipes.even_more_recipes.fluids2.brewing.Brewing;
import com.more_recipes.even_more_recipes.fluids2.brewing.BrewingTiers;
import com.more_recipes.even_more_recipes.fluids2.brewing.KettleBlockEntity;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;

import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * The Brewing Kettle's stirrer shaft (Create's half shaft sticking out of the top; renderer, or a Flywheel visual), for
 * the Kettle, the Compressed Kettle and the masters of the Parallel / Routed rows (the lanes take no shaft), and the
 * Carbonator's (see {@code CarbonatingClient}).
 */
public final class BrewingClient {

    private BrewingClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(BrewingClient::registerRenderers);
        modEventBus.addListener(BrewingClient::clientSetup);
    }

    /** Every block entity type whose block has a shaft on top. */
    private static java.util.List<BlockEntityType<? extends KettleBlockEntity>> types() {
        return java.util.List.of(Brewing.KETTLE_BE.get(), Brewing.COMPRESSED_KETTLE_BE.get(), com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines3.BREWING_KETTLE.type().get(),
            BrewingTiers.PARALLEL.masterType().get(), BrewingTiers.ROUTED.masterType().get());
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        for (BlockEntityType<? extends KettleBlockEntity> type : types())
            registerRenderer(event, type);
    }

    public static <T extends KettleBlockEntity> void registerRenderer(EntityRenderersEvent.RegisterRenderers event,
                                                                      BlockEntityType<T> type) {
        event.registerBlockEntityRenderer(type, KettleRenderer<T>::new);
    }

    private static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            for (BlockEntityType<? extends KettleBlockEntity> type : types())
                visual(type);
        });
    }

    public static <T extends KettleBlockEntity> void visual(BlockEntityType<T> type) {
        SimpleBlockEntityVisualizer.builder(type)
            .factory(SingleAxisRotatingVisual.ofZ(AllPartialModels.SHAFT_HALF))
            .skipVanillaRender(be -> true)
            .apply();
    }

    public static class KettleRenderer<T extends KettleBlockEntity> extends KineticBlockEntityRenderer<T> {

        public KettleRenderer(BlockEntityRendererProvider.Context context) {
            super(context);
        }

        @Override
        protected SuperByteBuffer getRotatedModel(T be, BlockState state) {
            return CachedBuffers.partialFacing(AllPartialModels.SHAFT_HALF, state, Direction.UP);
        }
    }
}
