package com.more_recipes.even_more_recipes.logext.vault;

import java.util.stream.Stream;

import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.source.ValueListDisplaySource;

import net.createmod.catnip.data.IntAttached;
import net.minecraft.network.chat.MutableComponent;

/** What a Display Link on a Vault Ledger shows: the vault's biggest item kinds with their counts. */
public class VaultLedgerDisplaySource extends ValueListDisplaySource {

    @Override
    protected Stream<IntAttached<MutableComponent>> provideEntries(DisplayLinkContext context, int maxRows) {
        if (!(context.getSourceBlockEntity() instanceof VaultLedgerBlockEntity ledger))
            return Stream.empty();
        return ledger.rows().stream().limit(maxRows)
            .map(row -> IntAttached.with(row.count(), row.stack().getHoverName().copy()));
    }

    @Override
    protected boolean valueFirst() {
        return true;
    }
}
