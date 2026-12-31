package com.more_recipes.even_more_recipes.measuring;

import java.util.List;

import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/** What a Display Link on any instrument or panel shows: the same lines as its goggle tooltip. */
public class InstrumentDisplaySource extends DisplaySource {

    @Override
    public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
        if (!(context.getSourceBlockEntity() instanceof InstrumentSource instrument))
            return EMPTY;
        return instrument.reading().lines().stream().map(Component::copy).toList();
    }

    @Override
    public int getPassiveRefreshTicks() {
        return 10;
    }
}
