package com.more_recipes.even_more_recipes.supply.control;

import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.source.ValueListDisplaySource;
import net.createmod.catnip.data.IntAttached;
import net.minecraft.network.chat.MutableComponent;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/** Display Links on the Stock Alarm Panel (rows in alarm) and the Order Scheduler (seconds to the next order). */
public final class ControlDisplaySources {

    private ControlDisplaySources() {}

    public abstract static class Values extends ValueListDisplaySource {
        @Override
        protected boolean valueFirst() {
            return true;
        }

        @Override
        public int getPassiveRefreshTicks() {
            return 40;
        }
    }

    public static class Alarms extends Values {
        @Override
        protected Stream<IntAttached<MutableComponent>> provideEntries(DisplayLinkContext context, int maxRows) {
            if (!(context.getSourceBlockEntity() instanceof AlarmPanelBlockEntity panel))
                return Stream.empty();
            List<IntAttached<MutableComponent>> out = new ArrayList<>();
            for (int i = 0; i < panel.rows().size(); i++)
                if (panel.stateOf(i) != AlarmPanelBlockEntity.OK)
                    out.add(IntAttached.with(panel.stockOf(i), panel.line(i).copy()));
            return out.stream().limit(maxRows);
        }
    }

    public static class Schedule extends Values {
        @Override
        protected Stream<IntAttached<MutableComponent>> provideEntries(DisplayLinkContext context, int maxRows) {
            if (!(context.getSourceBlockEntity() instanceof SchedulerBlockEntity scheduler))
                return Stream.empty();
            return Stream.of(IntAttached.with(Math.max(0, scheduler.secondsLeft()), scheduler.status().copy()))
                .limit(maxRows);
        }
    }
}
