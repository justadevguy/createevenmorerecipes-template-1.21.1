package com.more_recipes.even_more_recipes.traps.client;

import com.more_recipes.even_more_recipes.traps.Traps;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.content.kinetics.base.ShaftVisual;

import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * Client-side registration for Traps & Fortifications (Flywheel visuals & fallback kinetic renderers).
 */
public final class TrapsClient {

    private TrapsClient() {}

    public static void init(IEventBus modEventBus) {
        // No custom partials needed; kinetic traps use standard shaft visuals
    }

    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(Traps.TRAP_KINETIC_BE.get(), KineticBlockEntityRenderer::new);
    }

    public static void registerVisuals() {
        SimpleBlockEntityVisualizer.builder(Traps.TRAP_KINETIC_BE.get())
                .factory(ShaftVisual::new)
                .skipVanillaRender(be -> false)
                .apply();
    }
}
