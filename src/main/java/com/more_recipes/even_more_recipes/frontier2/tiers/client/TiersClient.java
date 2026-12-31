package com.more_recipes.even_more_recipes.frontier2.tiers.client;

import java.util.LinkedHashMap;
import java.util.Map;

import com.more_recipes.even_more_recipes.frontier2.tiers.Tiers;
import com.more_recipes.even_more_recipes.workshop.client.SpinningPartRenderer;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** The spinning part of every tier twin ({@link Tiers#TWINS}): the plain machine's part model, copied under the twin's own id. */
@SuppressWarnings({"unchecked", "rawtypes"})
public final class TiersClient {

    private static final Map<String, PartialModel> PARTS = new LinkedHashMap<>();

    static {
        for (Tiers.Twin twin : Tiers.TWINS)
            PARTS.put(twin.id(), SpinningPartRenderer.partial(twin.id() + "/" + twin.part()));
    }

    private TiersClient() {}

    /** From {@code Frontier2Client.init}, during client mod construction (partials must exist before models load). */
    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(TiersClient::registerRenderers);
        modEventBus.addListener(TiersClient::registerVisuals);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        for (Tiers.Twin twin : Tiers.TWINS)
            SpinningPartRenderer.register(event, (BlockEntityType) twin.machine().type().get(), PARTS.get(twin.id()));
    }

    private static void registerVisuals(FMLClientSetupEvent event) {
        for (Tiers.Twin twin : Tiers.TWINS)
            SpinningPartRenderer.visual((BlockEntityType) twin.machine().type().get(), PARTS.get(twin.id()));
    }
}
