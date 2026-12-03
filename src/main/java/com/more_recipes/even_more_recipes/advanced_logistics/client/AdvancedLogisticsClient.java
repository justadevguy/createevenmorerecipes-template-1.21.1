package com.more_recipes.even_more_recipes.advanced_logistics.client;

import com.more_recipes.even_more_recipes.advanced_logistics.AdvancedLogistics;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmRenderer;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmVisual;
import com.simibubi.create.content.redstone.displayLink.LinkBulbRenderer;
import com.simibubi.create.foundation.blockEntity.renderer.SmartBlockEntityRenderer;

import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Client registration for the advanced logistics blocks, called from CreateEvenMoreRecipesClient. */
public final class AdvancedLogisticsClient {

    /** From the client constructor: partials must exist before models load. */
    public static void init() {
        AdvancedArmPartials.init();
    }

    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        // The display link's glowing bulb, as Create registers it for its own link.
        event.registerBlockEntityRenderer(AdvancedLogistics.ADVANCED_DISPLAY_LINK_BE.get(), LinkBulbRenderer::new);
        // The redstone link's frequency items.
        event.registerBlockEntityRenderer(AdvancedLogistics.ADVANCED_REDSTONE_LINK_BE.get(), SmartBlockEntityRenderer::new);
        // The arm without Flywheel (ArmRendererMixin picks the recoloured parts); also the held item, which it draws
        // even with Flywheel on.
        event.registerBlockEntityRenderer(AdvancedLogistics.ADVANCED_MECHANICAL_ARM_BE.get(), ArmRenderer::new);
    }

    public static void registerVisuals(FMLClientSetupEvent event) {
        // Like Create, keep the vanilla renderer on alongside the visual: it draws the held item.
        SimpleBlockEntityVisualizer.builder(AdvancedLogistics.ADVANCED_MECHANICAL_ARM_BE.get())
            .factory(ArmVisual::new)
            .skipVanillaRender(be -> false)
            .apply();
    }

    private AdvancedLogisticsClient() {}
}
