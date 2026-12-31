package com.more_recipes.even_more_recipes.fluids2.agro.client;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.fluids2.brewing.KettleBlockEntity;
import com.more_recipes.even_more_recipes.fluids2.brewing.client.BrewingClient;
import com.more_recipes.even_more_recipes.fluids2.digester.Digesting;
import com.more_recipes.even_more_recipes.fluids2.hydrolyzer.Hydrolysis;
import com.more_recipes.even_more_recipes.fluids2.osmosis.Osmosis;

import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Client side of stage X4: the Kettle shafts of the shaft-driven machines. */
public final class AgroClient {

    private AgroClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(AgroClient::registerRenderers);
        modEventBus.addListener(AgroClient::clientSetup);
    }

    private static List<BlockEntityType<? extends KettleBlockEntity>> shaftTypes() {
        List<BlockEntityType<? extends KettleBlockEntity>> types = new ArrayList<>(Digesting.shaftTypes());
        types.add(com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines5c.SEWAGE_DIGESTER.type().get());
        types.addAll(Osmosis.shaftTypes());
        types.addAll(Hydrolysis.shaftTypes());
        return types;
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        for (var type : shaftTypes())
            BrewingClient.registerRenderer(event, type);
    }

    private static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            for (var type : shaftTypes())
                BrewingClient.visual(type);
        });
    }
}
