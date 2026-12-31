package com.more_recipes.even_more_recipes.supply.contracts;

import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.source.ValueListDisplaySource;
import net.createmod.catnip.data.IntAttached;
import net.minecraft.network.chat.MutableComponent;

import java.util.stream.Stream;
import net.minecraft.network.chat.Component;

/** Display Links: the board lists percent and title, the dock lists what each line has received. */
public final class ContractDisplaySources {

    private ContractDisplaySources() {}

    public static class Board extends ValueListDisplaySource {
        @Override
        protected Stream<IntAttached<MutableComponent>> provideEntries(DisplayLinkContext context, int maxRows) {
            if (!(context.getSourceBlockEntity() instanceof ContractBoardBlockEntity board))
                return Stream.empty();
            return board.contracts().stream().limit(maxRows)
                .map(ref -> IntAttached.with(ref.percent(), ref.title().copy()));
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

    public static class Company extends ValueListDisplaySource {
        @Override
        protected Stream<IntAttached<MutableComponent>> provideEntries(DisplayLinkContext context, int maxRows) {
            if (!(context.getSourceBlockEntity() instanceof CompanyLedgerBlockEntity ledger))
                return Stream.empty();
            return ledger.rows().stream().limit(maxRows)
                .map(row -> IntAttached.with(row.reputation(), Component.literal(row.name())));
        }

        @Override
        protected boolean valueFirst() {
            return false;
        }

        @Override
        public int getPassiveRefreshTicks() {
            return 100;
        }
    }

    public static class Dock extends ValueListDisplaySource {
        @Override
        protected Stream<IntAttached<MutableComponent>> provideEntries(DisplayLinkContext context, int maxRows) {
            if (!(context.getSourceBlockEntity() instanceof DeliveryDockBlockEntity dock) || dock.ref() == null)
                return Stream.empty();
            return dock.ref().lines().stream().limit(maxRows)
                .map(line -> IntAttached.with(Math.max(0, line.need() - line.have()), line.text().copy()));
        }

        @Override
        protected boolean valueFirst() {
            return false;
        }

        @Override
        public int getPassiveRefreshTicks() {
            return 40;
        }
    }
}
