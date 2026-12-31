package com.more_recipes.even_more_recipes.logistics2.tube;

import java.util.List;

import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/** What a Display Link on a Tube Port shows: packages it has delivered or sent, and the last address. */
public class TubePortDisplaySource extends DisplaySource {

    @Override
    public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
        if (!(context.getSourceBlockEntity() instanceof TubePortBlockEntity port))
            return EMPTY;
        MutableComponent count = Component.translatable("createevenmorerecipes.logistics2.tube.moved", port.packagesMoved());
        if (stats.maxRows() < 2 || port.lastAddress().isEmpty())
            return List.of(count);
        return List.of(count, Component.translatable("createevenmorerecipes.logistics2.tube.last", PackageTubes.shown(port.lastAddress())));
    }

    @Override
    public int getPassiveRefreshTicks() {
        return 20;
    }
}
