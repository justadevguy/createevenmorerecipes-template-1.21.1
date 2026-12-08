package com.more_recipes.even_more_recipes.millworks.storage;

import java.util.List;

import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/** What a Display Link on a Shipping Container shows: slots used out of 54. */
public class ContainerDisplaySource extends DisplaySource {

    @Override
    public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
        if (!(context.getSourceBlockEntity() instanceof ShippingContainerBlockEntity be))
            return EMPTY;
        return List.of(Component.translatable("createevenmorerecipes.display_source.shipping_container.slots", be.usedSlots(),
            MillStorage.CONTAINER_SLOTS));
    }

    @Override
    public int getPassiveRefreshTicks() {
        return 20;
    }
}
