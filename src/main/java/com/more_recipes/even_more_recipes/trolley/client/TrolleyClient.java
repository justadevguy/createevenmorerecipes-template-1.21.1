package com.more_recipes.even_more_recipes.trolley.client;

import com.more_recipes.even_more_recipes.trolley.TankerTrolleyItem;
import com.more_recipes.even_more_recipes.trolley.Trolleys;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.DyedItemColor;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;

/**
 * Client side of the trolleys: every trolley model has a paint band with tint index 0; this item colour handler tints it with
 * the trolley's {@code dyed_color} (white = the unpainted silver band). The band is drawn the same in hand, in the inventory
 * and in flight, which renders the stack through the item renderer.
 */
public final class TrolleyClient {
    private TrolleyClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(TrolleyClient::registerItemColors);
        modEventBus.addListener(TrolleyClient::registerRenderers);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(Trolleys.STAND_BE.get(), TrolleyDisplayStandRenderer::new);
    }

    private static void registerItemColors(RegisterColorHandlersEvent.Item event) {
        Item[] trolleys = Trolleys.trolleyItems().stream().filter(h -> !(h.get() instanceof TankerTrolleyItem))
            .map(h -> (Item) h.get()).toArray(Item[]::new);
        event.register((stack, tintIndex) -> tintIndex == 0 ? 0xFF000000 | DyedItemColor.getOrDefault(stack, 0xFFFFFF) : 0xFFFFFFFF,
            trolleys);
        // Tanker Trolleys: tint index 1 is the tank window, drawn in the colour of the fluid inside (dark grey when empty).
        event.register((stack, tintIndex) -> {
            if (tintIndex == 0)
                return 0xFF000000 | DyedItemColor.getOrDefault(stack, 0xFFFFFF);
            if (tintIndex != 1)
                return 0xFFFFFFFF;
            FluidStack fluid = TankerTrolleyItem.fluid(stack);
            return fluid.isEmpty() ? 0xFF3A3F46 : IClientFluidTypeExtensions.of(fluid.getFluid()).getTintColor(fluid) | 0xFF000000;
        }, Trolleys.TANKER_TROLLEY.get(), Trolleys.COMPRESSED_TANKER_TROLLEY.get(), Trolleys.INSULATED_TANKER_TROLLEY.get());
    }
}
