package com.more_recipes.even_more_recipes.indlog.shift;

import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.source.SingleLineDisplaySource;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/** A Display Link on a Shift Timer: "On shift 06:00-14:00, ends in 3h" or "Off shift, starts in 5h". */
public class ShiftTimerDisplaySource extends SingleLineDisplaySource {

    @Override
    protected MutableComponent provideLine(DisplayLinkContext context, DisplayTargetStats stats) {
        if (!(context.getSourceBlockEntity() instanceof ShiftTimerBlockEntity timer))
            return EMPTY_LINE.copy();
        String window = ShiftTimerBlockEntity.clock(timer.startHour()) + "-"
            + ShiftTimerBlockEntity.clock(timer.startHour() + timer.lengthHours());
        return Component.translatable(timer.isOn()
            ? "createevenmorerecipes.display_source.shift_timer.on" : "createevenmorerecipes.display_source.shift_timer.off",
            window, timer.hoursToChange());
    }

    @Override
    protected boolean allowsLabeling(DisplayLinkContext context) {
        return true;
    }

    @Override
    public int getPassiveRefreshTicks() {
        return 100;
    }
}
