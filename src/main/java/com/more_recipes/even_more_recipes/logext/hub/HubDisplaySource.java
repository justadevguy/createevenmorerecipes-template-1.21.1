package com.more_recipes.even_more_recipes.logext.hub;

import java.util.List;

import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;

import net.minecraft.network.chat.MutableComponent;

/** What a Display Link on a Compressed Hub shows: how many hosts it serves and whether they are shut. */
public class HubDisplaySource extends DisplaySource {

    @Override
    public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
        return context.getSourceBlockEntity() instanceof LogExtHubBlockEntity hub ? hub.readout() : EMPTY;
    }

    @Override
    public int getPassiveRefreshTicks() {
        return 20;
    }
}
