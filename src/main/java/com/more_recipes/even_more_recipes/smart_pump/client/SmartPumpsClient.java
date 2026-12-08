package com.more_recipes.even_more_recipes.smart_pump.client;

import com.more_recipes.even_more_recipes.smart_pump.SmartPumps;
import com.more_recipes.even_more_recipes.tiered_fluids.client.TieredFluidPartials;
import com.more_recipes.even_more_recipes.tiered_fluids.client.TieredPipeAttachmentModel;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.CreateClient;
import com.simibubi.create.content.fluids.PipeAttachmentModel;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Client registration of the Smart Mechanical Pump family: model swaps, renderers and Flywheel visuals. */
public final class SmartPumpsClient {

    /** Must run during client mod construction (model swaps, partials already created by TieredFluidsClient). */
    public static void init() {
        var models = CreateClient.MODEL_SWAPPER.getCustomBlockModels();
        for (SmartPumps.Entry entry : SmartPumps.ALL) {
            if (entry.tier() == null) {
                // Create's own registration of the Mechanical Pump.
                models.register(entry.block().getId(), PipeAttachmentModel::withAO);
            } else {
                TieredFluidPartials partials = TieredFluidPartials.of(entry.tier());
                models.register(entry.block().getId(), model -> new TieredPipeAttachmentModel(model, partials));
            }
        }
    }

    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        for (SmartPumps.Entry entry : SmartPumps.ALL) {
            TieredFluidPartials partials = entry.tier() == null ? null : TieredFluidPartials.of(entry.tier());
            event.registerBlockEntityRenderer(entry.type().get(), context -> new SmartPumpRenderer(context, partials));
        }
    }

    public static void registerVisuals(FMLClientSetupEvent event) {
        for (SmartPumps.Entry entry : SmartPumps.ALL) {
            PartialModel cog = entry.tier() == null
                ? AllPartialModels.MECHANICAL_PUMP_COG
                : TieredFluidPartials.of(entry.tier()).pumpCog;
            // Spinning pump cog.
            SimpleBlockEntityVisualizer.builder(entry.type().get())
                .factory(SingleAxisRotatingVisual.ofZ(cog))
                .skipVanillaRender(be -> false)
                .apply();
        }
    }

    private SmartPumpsClient() {}
}
