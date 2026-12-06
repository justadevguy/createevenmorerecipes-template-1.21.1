package com.more_recipes.even_more_recipes.frontier.bench.client;

import com.more_recipes.even_more_recipes.frontier.bench.CraftingBenches;
import com.more_recipes.even_more_recipes.workshop.client.SpinningPartRenderer;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

/** The Brass Crafting Bench's screen and its spinning shaft stub (a partial turning with the shaft below). */
public final class BrassCraftingBenchClient {

    public static final PartialModel SHAFT = SpinningPartRenderer.partial("brass_crafting_bench/shaft");

    private BrassCraftingBenchClient() {}

    /** From {@code FrontierClient.init}, during client mod construction (partials must exist before models load). */
    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(BrassCraftingBenchClient::registerScreens);
        modEventBus.addListener(BrassCraftingBenchClient::registerRenderers);
        modEventBus.addListener(BrassCraftingBenchClient::registerVisuals);
    }

    private static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(CraftingBenches.MENU.get(), BrassCraftingBenchScreen::new);
    }

    /** Moving part when Flywheel is off. */
    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        SpinningPartRenderer.register(event, CraftingBenches.BENCH_BE.get(), SHAFT);
    }

    /** Moving part when Flywheel is on. */
    private static void registerVisuals(FMLClientSetupEvent event) {
        SpinningPartRenderer.visual(CraftingBenches.BENCH_BE.get(), SHAFT);
    }
}
