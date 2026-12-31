package com.more_recipes.even_more_recipes.supply.client;

import com.more_recipes.even_more_recipes.supply.SupplyChain;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

/** Client side of the Supply Chain: the fluid stand-in's renderer. */
public final class SupplyClient {

    private SupplyClient() {}

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(SupplyClient::registerClientExtensions);
    }

    private static void registerClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerItem(new IClientItemExtensions() {
            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                return FluidStockRenderer.INSTANCE;
            }
        }, SupplyChain.FLUID_STOCK.get());
    }
}
