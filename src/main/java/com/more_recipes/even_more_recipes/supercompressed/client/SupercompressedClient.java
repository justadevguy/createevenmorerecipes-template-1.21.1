package com.more_recipes.even_more_recipes.supercompressed.client;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.compressed_kinetics.client.CompressedMillstoneRenderer;
import com.more_recipes.even_more_recipes.supercompressed.Supercompressed;
import com.simibubi.create.content.fluids.drain.ItemDrainRenderer;
import com.simibubi.create.content.fluids.spout.SpoutRenderer;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Client side of the Supercompressed tier: partials, renderers (Flywheel off) and visuals (Flywheel on). */
public final class SupercompressedClient {

    /** Titanium cog of the Supercompressed Millstone. */
    public static final PartialModel MILLSTONE_COG = partial("supercompressed_millstone/inner");
    /** The whole spinning Supercompressed Crushing Wheel. */
    public static final PartialModel CRUSHING_WHEEL = partial("supercompressed_crushing_wheel/block");

    private SupercompressedClient() {}

    /** Must run during client mod construction, before models load (loading this class creates the partials). */
    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(SupercompressedClient::registerRenderers);
        modEventBus.addListener(SupercompressedClient::registerVisuals);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        // Spout fluid and nozzle (SpoutRendererMixin picks the titanium nozzle parts), drain fluid and held item.
        event.registerBlockEntityRenderer(Supercompressed.SPOUT_BE.get(), SpoutRenderer::new);
        event.registerBlockEntityRenderer(Supercompressed.ITEM_DRAIN_BE.get(), ItemDrainRenderer::new);
        event.registerBlockEntityRenderer(Supercompressed.MILLSTONE_BE.get(),
            context -> new CompressedMillstoneRenderer(context, MILLSTONE_COG));
        // The whole wheel spins: Create's renderer draws the block's own model.
        event.registerBlockEntityRenderer(Supercompressed.CRUSHING_WHEEL_BE.get(), KineticBlockEntityRenderer::new);
    }

    private static void registerVisuals(FMLClientSetupEvent event) {
        SimpleBlockEntityVisualizer.builder(Supercompressed.MILLSTONE_BE.get())
                .factory(SingleAxisRotatingVisual.of(MILLSTONE_COG))
                .skipVanillaRender(be -> false)
                .apply();
        SimpleBlockEntityVisualizer.builder(Supercompressed.CRUSHING_WHEEL_BE.get())
                .factory(SingleAxisRotatingVisual.of(CRUSHING_WHEEL))
                .skipVanillaRender(be -> false)
                .apply();
    }

    private static PartialModel partial(String path) {
        return PartialModel.of(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "block/" + path));
    }
}
