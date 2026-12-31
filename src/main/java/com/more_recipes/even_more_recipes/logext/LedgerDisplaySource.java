package com.more_recipes.even_more_recipes.logext;

import java.util.stream.Stream;

import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.source.ValueListDisplaySource;

import net.createmod.catnip.data.IntAttached;
import net.minecraft.network.chat.MutableComponent;

/** What a Display Link on a ledger extension (Link Ledger, Gauge Ledger) shows: the biggest item kinds with their counts. */
public class LedgerDisplaySource extends ValueListDisplaySource {

    @Override
    protected Stream<IntAttached<MutableComponent>> provideEntries(DisplayLinkContext context, int maxRows) {
        if (!(context.getSourceBlockEntity() instanceof LedgerRows.Holder ledger))
            return Stream.empty();
        return ledger.topRows().stream().limit(maxRows)
            .map(row -> IntAttached.with((int) Math.min(Integer.MAX_VALUE, row.count()), row.stack().getHoverName().copy()));
    }

    @Override
    protected boolean valueFirst() {
        return true;
    }
}
