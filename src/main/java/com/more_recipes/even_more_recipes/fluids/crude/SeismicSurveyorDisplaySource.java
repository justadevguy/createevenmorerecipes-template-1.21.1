package com.more_recipes.even_more_recipes.fluids.crude;

import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;

import net.minecraft.network.chat.MutableComponent;

/** What a Display Link on a Seismic Surveyor shows: the 5 rows of its survey grid, then its own chunk. */
public class SeismicSurveyorDisplaySource extends DisplaySource {

    @Override
    public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
        if (!(context.getSourceBlockEntity() instanceof SeismicSurveyorBlockEntity be) || !be.hasReport())
            return EMPTY;
        List<MutableComponent> lines = new ArrayList<>(be.gridRows());
        lines.addAll(be.ownLines());
        return lines;
    }

    @Override
    public int getPassiveRefreshTicks() {
        return 40;
    }
}
