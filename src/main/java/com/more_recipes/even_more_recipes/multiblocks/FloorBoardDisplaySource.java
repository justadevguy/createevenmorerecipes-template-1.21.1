package com.more_recipes.even_more_recipes.multiblocks;

import java.util.List;

import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;

import net.minecraft.network.chat.MutableComponent;

/** A Display Link on a Factory Floor Board: one line per listed structure. */
public class FloorBoardDisplaySource extends DisplaySource {

    @Override
    public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
        if (!(context.getSourceBlockEntity() instanceof FloorBoardBlockEntity board))
            return EMPTY;
        return board.lines().stream().limit(stats.maxRows()).map(line -> line.copy()).toList();
    }

    @Override
    public int getPassiveRefreshTicks() {
        return 40;
    }
}
