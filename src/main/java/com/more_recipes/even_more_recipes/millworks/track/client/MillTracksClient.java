package com.more_recipes.even_more_recipes.millworks.track.client;

import com.more_recipes.even_more_recipes.millworks.track.MillTracks;
import com.simibubi.create.content.trains.track.TrackBlock;
import com.simibubi.create.content.trains.track.TrackModel;
import com.simibubi.create.CreateClient;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

/**
 * Client side of M6a: the tilt-aware {@link TrackModel} wrapper on each track block's baked model (Create does this
 * in Registrate's onRegister) and Create's multi-position destroy effects. The tie / segment partial models are made
 * by {@code TrackMaterialFactory.standardModels()} when {@link MillTracks} loads, before models load.
 */
public final class MillTracksClient {

    private MillTracksClient() {}

    /** From the client mod constructor. */
    public static void init(IEventBus modEventBus) {
        var models = CreateClient.MODEL_SWAPPER.getCustomBlockModels();
        for (var block : MillTracks.blocks())
            models.register(block.getId(), TrackModel::new);
        modEventBus.addListener(MillTracksClient::registerExtensions);
    }

    private static void registerExtensions(RegisterClientExtensionsEvent event) {
        TrackBlock.RenderProperties props = new TrackBlock.RenderProperties();
        for (var block : MillTracks.blocks())
            event.registerBlock(props, block.get());
    }
}
