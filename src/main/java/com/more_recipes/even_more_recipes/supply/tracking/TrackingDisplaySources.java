package com.more_recipes.even_more_recipes.supply.tracking;

import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.source.SingleLineDisplaySource;
import com.simibubi.create.content.redstone.displayLink.source.ValueListDisplaySource;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;
import net.createmod.catnip.data.IntAttached;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;

import java.util.stream.Stream;

/** Display Link sources of the Scan Post (the last scan) and the Lost Package Office (overdue shipments). */
public final class TrackingDisplaySources {

    public static class LastScan extends SingleLineDisplaySource {

        @Override
        protected MutableComponent provideLine(DisplayLinkContext context, DisplayTargetStats stats) {
            if (!(context.getSourceBlockEntity() instanceof ScanPostBlockEntity post) || post.lastNumber() == 0)
                return Component.literal("-");
            return Component.literal("#" + post.lastNumber() + " " + post.lastAddress());
        }

        @Override
        protected boolean allowsLabeling(DisplayLinkContext context) {
            return true;
        }

        @Override
        public int getPassiveRefreshTicks() {
            return 10;
        }
    }

    /** Minutes waited, then "#n address". */
    public static class Overdue extends ValueListDisplaySource {

        @Override
        protected Stream<IntAttached<MutableComponent>> provideEntries(DisplayLinkContext context, int maxRows) {
            if (!(context.level() instanceof ServerLevel level)
                || !(context.getSourceBlockEntity() instanceof LostOfficeBlockEntity))
                return Stream.empty();
            long now = level.getServer().overworld().getGameTime();
            return PackageLedger.get(level.getServer()).overdue(now, maxRows).stream()
                .map(s -> IntAttached.with((int) Math.min(Integer.MAX_VALUE, (now - s.updated()) / 1200),
                    Component.literal("#" + s.number + " " + (s.address.isBlank() ? "-" : s.address))));
        }

        @Override
        protected boolean valueFirst() {
            return true;
        }

        @Override
        public int getPassiveRefreshTicks() {
            return 100;
        }
    }

    private TrackingDisplaySources() {}
}
