package com.more_recipes.even_more_recipes.fluids2.polymers.client;

import com.more_recipes.even_more_recipes.fluids2.brewing.KettleBlockEntity;
import com.more_recipes.even_more_recipes.fluids2.brewing.client.BrewingClient;
import com.more_recipes.even_more_recipes.fluids2.layup.Layup;
import com.more_recipes.even_more_recipes.fluids2.molder.Molding;

import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Client side of stage X2: the Molder family's and the Layup Table's shafts (the Kettle's renderer and visual). */
public final class PolymersClient {

    private PolymersClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(PolymersClient::registerRenderers);
        modEventBus.addListener(PolymersClient::clientSetup);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        for (BlockEntityType<? extends KettleBlockEntity> type : Molding.shaftTypes())
            BrewingClient.registerRenderer(event, type);
        BrewingClient.registerRenderer(event, Layup.TABLE_BE.get());
    }

    private static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            for (BlockEntityType<? extends KettleBlockEntity> type : Molding.shaftTypes())
                BrewingClient.visual(type);
            BrewingClient.visual(Layup.TABLE_BE.get());
        });
    }
}
