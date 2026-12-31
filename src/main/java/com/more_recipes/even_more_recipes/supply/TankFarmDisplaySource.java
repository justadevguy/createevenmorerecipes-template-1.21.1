package com.more_recipes.even_more_recipes.supply;

import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.source.ValueListDisplaySource;
import net.createmod.catnip.data.IntAttached;
import net.minecraft.network.chat.MutableComponent;

import java.util.stream.Stream;

/** A Display Link on a Tank Farm Board: each fluid with its buckets, the largest first. */
public class TankFarmDisplaySource extends ValueListDisplaySource {

    @Override
    protected Stream<IntAttached<MutableComponent>> provideEntries(DisplayLinkContext context, int maxRows) {
        if (!(context.getSourceBlockEntity() instanceof TankFarmBoardBlockEntity board))
            return Stream.empty();
        return NetworkTanks.totals(board.getLevel(), board.network()).stream().limit(maxRows)
            .map(entry -> IntAttached.with((int) Math.min(Integer.MAX_VALUE, entry.amount() / 1000),
                entry.fluid().getHoverName().copy()));
    }

    @Override
    protected boolean valueFirst() {
        return true;
    }

    @Override
    public int getPassiveRefreshTicks() {
        return 40;
    }
}
