package com.more_recipes.even_more_recipes.millworks.pneumatic;

import java.util.List;

import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/** What a Display Link on a Pneumatic Tube Endpoint shows: the number of items it has moved in total. */
public class EndpointDisplaySource extends DisplaySource {

    @Override
    public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
        if (!(context.getSourceBlockEntity() instanceof PneumaticEndpointBlockEntity endpoint))
            return EMPTY;
        return List.of(Component.translatable("createevenmorerecipes.display_source.pneumatic_tube_endpoint.moved",
            endpoint.itemsMoved()));
    }

    @Override
    public int getPassiveRefreshTicks() {
        return 20;
    }
}
