package com.more_recipes.even_more_recipes.drivetrain.client;

import com.more_recipes.even_more_recipes.drivetrain.stage1.client.DrivetrainStage1Client;

import net.neoforged.bus.api.IEventBus;

/**
 * Client-side hooks for the Drivetrain & Gearing update: partials, renderers, Flywheel visuals, and custom models.
 */
public final class DrivetrainClient {

    private DrivetrainClient() {}

    public static void init(IEventBus modEventBus) {
        DrivetrainStage1Client.init(modEventBus);
    }
}
