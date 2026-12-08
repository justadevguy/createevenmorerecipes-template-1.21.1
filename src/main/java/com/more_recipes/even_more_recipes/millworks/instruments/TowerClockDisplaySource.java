package com.more_recipes.even_more_recipes.millworks.instruments;

import java.util.List;

import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/** What a Display Link on a Tower Clock shows: the time as {@code HH:MM}. */
public class TowerClockDisplaySource extends DisplaySource {

    @Override
    public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
        long time = context.level().getDayTime();
        return List.of(Component.literal(String.format("%02d:%02d", TowerClockBlockEntity.hourOf(time),
            TowerClockBlockEntity.minuteOf(time))));
    }

    @Override
    public int getPassiveRefreshTicks() {
        return 20;
    }
}
