package com.more_recipes.even_more_recipes.fluids.drilling;

import java.util.List;

import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;

import net.minecraft.network.chat.MutableComponent;

/** What a Display Link on a Well Logger shows: the same lines as its goggles. */
public class WellLoggerDisplaySource extends DisplaySource {

    @Override
    public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
        return context.getSourceBlockEntity() instanceof WellLoggerBlockEntity logger ? logger.lines() : EMPTY;
    }

    @Override
    public int getPassiveRefreshTicks() {
        return 20;
    }
}
