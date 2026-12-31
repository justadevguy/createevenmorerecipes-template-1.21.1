package com.more_recipes.even_more_recipes.fluidindustry.heat;

import java.util.List;

import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;

import net.minecraft.network.chat.MutableComponent;

/** What a Display Link on a Heat Meter shows: the heat it reads and the amount of thermal oil. */
public class HeatMeterDisplaySource extends DisplaySource {

    @Override
    public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
        return context.getSourceBlockEntity() instanceof HeatMeterBlockEntity meter
            ? List.of(meter.heatLine(), meter.oilLine()) : EMPTY;
    }

    @Override
    public int getPassiveRefreshTicks() {
        return 20;
    }
}
