package com.more_recipes.even_more_recipes.logistics2.gateway;

import java.util.List;

import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/** What a Display Link on a Network Gateway shows: items moved each way in the last minute (one line: both). */
public class NetworkGatewayDisplaySource extends DisplaySource {

    @Override
    public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
        if (!(context.getSourceBlockEntity() instanceof NetworkGatewayBlockEntity gateway))
            return EMPTY;
        String key = "createevenmorerecipes.network_gateway.display.";
        MutableComponent home = Component.translatable(key + "into_home", gateway.lastMinute(true));
        MutableComponent remote = Component.translatable(key + "into_remote", gateway.lastMinute(false));
        if (stats.maxRows() < 2)
            return List.of(Component.translatable(key + "both", gateway.lastMinute(true), gateway.lastMinute(false)));
        return List.of(home, remote);
    }

    @Override
    public int getPassiveRefreshTicks() {
        return 20;
    }
}
