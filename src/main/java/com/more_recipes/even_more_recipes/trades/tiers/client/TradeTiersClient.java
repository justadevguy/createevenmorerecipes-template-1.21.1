package com.more_recipes.even_more_recipes.trades.tiers.client;

import java.util.LinkedHashMap;
import java.util.Map;

import com.more_recipes.even_more_recipes.trades.tiers.TradeTiers;
import com.more_recipes.even_more_recipes.workshop.client.SpinningPartRenderer;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Spinning parts of the Trades tier twins (each twin has its own copy of the plain bench's part model). */
@SuppressWarnings({"unchecked", "rawtypes"})
public final class TradeTiersClient {

    private static final Map<String, PartialModel> PARTS = new LinkedHashMap<>();

    static {
        for (TradeTiers.Twin twin : TradeTiers.TWINS)
            PARTS.put(twin.id(), SpinningPartRenderer.partial(twin.id() + "/" + twin.part()));
    }

    private TradeTiersClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(TradeTiersClient::registerRenderers);
        modEventBus.addListener(TradeTiersClient::registerVisuals);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        for (TradeTiers.Twin twin : TradeTiers.TWINS)
            SpinningPartRenderer.register(event, (BlockEntityType) twin.machine().type().get(), PARTS.get(twin.id()));
    }

    private static void registerVisuals(FMLClientSetupEvent event) {
        for (TradeTiers.Twin twin : TradeTiers.TWINS)
            SpinningPartRenderer.visual((BlockEntityType) twin.machine().type().get(), PARTS.get(twin.id()));
    }
}
