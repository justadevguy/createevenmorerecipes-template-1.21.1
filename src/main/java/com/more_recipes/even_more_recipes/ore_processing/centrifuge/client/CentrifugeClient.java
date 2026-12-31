package com.more_recipes.even_more_recipes.ore_processing.centrifuge.client;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.ore_processing.centrifuge.CentrifugeBlockEntity;
import com.more_recipes.even_more_recipes.ore_processing.centrifuge.Centrifuges;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** The Centrifuge's spinning drum: a partial model drawn by a renderer (Flywheel off) or a visual (Flywheel on). */
public final class CentrifugeClient {

    public static final PartialModel DRUM = partial("centrifuge/drum");
    public static final PartialModel COMPRESSED_DRUM = partial("compressed_centrifuge/drum");
    public static final PartialModel SUPER_DRUM = partial("supercompressed_centrifuge/drum");

    private CentrifugeClient() {}

    /** Must run during client mod construction, before models load. */
    public static void init() {}

    private static PartialModel partial(String path) {
        return PartialModel.of(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "block/" + path));
    }

    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(Centrifuges.CENTRIFUGE_BE.get(), CentrifugeRenderer::new);
        event.registerBlockEntityRenderer(Centrifuges.COMPRESSED_CENTRIFUGE_BE.get(), CentrifugeRenderer::new);
        event.registerBlockEntityRenderer(com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines3.CENTRIFUGE.type().get(), CentrifugeRenderer::new);
    }

    public static void registerVisuals() {
        SimpleBlockEntityVisualizer.builder(Centrifuges.CENTRIFUGE_BE.get())
            .factory(SingleAxisRotatingVisual.of(DRUM))
            .skipVanillaRender(be -> true)
            .apply();
        SimpleBlockEntityVisualizer.builder(Centrifuges.COMPRESSED_CENTRIFUGE_BE.get())
            .factory(SingleAxisRotatingVisual.of(COMPRESSED_DRUM))
            .skipVanillaRender(be -> true)
            .apply();
        SimpleBlockEntityVisualizer.builder(com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines3.CENTRIFUGE.type().get())
            .factory(SingleAxisRotatingVisual.of(SUPER_DRUM))
            .skipVanillaRender(be -> true)
            .apply();
    }

    /** Create's renderer (used when Flywheel is off) drawing the drum of the right tier. */
    public static class CentrifugeRenderer extends KineticBlockEntityRenderer<CentrifugeBlockEntity> {

        public CentrifugeRenderer(BlockEntityRendererProvider.Context context) {
            super(context);
        }

        @Override
        protected SuperByteBuffer getRotatedModel(CentrifugeBlockEntity be, BlockState state) {
            return CachedBuffers.partial(be.compressionTier() == com.more_recipes.even_more_recipes.compressed_kinetics.CompressionTier.SUPER
                ? SUPER_DRUM : be.isCompressed() ? COMPRESSED_DRUM : DRUM, state);
        }
    }
}
