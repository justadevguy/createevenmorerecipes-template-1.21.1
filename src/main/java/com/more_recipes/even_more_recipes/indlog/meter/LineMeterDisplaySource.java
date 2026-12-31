package com.more_recipes.even_more_recipes.indlog.meter;

import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.source.SingleLineDisplaySource;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;

import net.minecraft.network.chat.MutableComponent;

/** A Display Link on a Line Efficiency Meter: "83% supplied, 7% starved, 10% idle, 120/min". */
public class LineMeterDisplaySource extends SingleLineDisplaySource {

    @Override
    protected MutableComponent provideLine(DisplayLinkContext context, DisplayTargetStats stats) {
        if (!(context.getSourceBlockEntity() instanceof LineEfficiencyMeterBlockEntity meter) || meter.reading().ports() == 0)
            return EMPTY_LINE.copy();
        return LineEfficiencyMeterBlockEntity.summary(meter.reading()).copy();
    }

    @Override
    protected boolean allowsLabeling(DisplayLinkContext context) {
        return true;
    }

    @Override
    public int getPassiveRefreshTicks() {
        return 20;
    }
}
