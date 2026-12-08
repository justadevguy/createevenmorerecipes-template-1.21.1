package com.more_recipes.even_more_recipes.fluids.crude;

import java.util.List;

import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/** What a Display Link on a Wellhead shows: the oil in its tank, the pump rate and the deposit's size and what is left. */
public class WellheadDisplaySource extends DisplaySource {

    private static final String KEY = "createevenmorerecipes.display_source.wellhead.";

    @Override
    public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
        if (!(context.getSourceBlockEntity() instanceof WellheadBlockEntity well))
            return EMPTY;
        OilDeposit deposit = well.reportedDeposit();
        Component oil = well.output().isEmpty() ? Component.translatable(KEY + "empty") : well.output().getFluid().getHoverName();
        MutableComponent tank = Component.translatable(KEY + "tank", oil, well.output().getFluidAmount(), WellheadBlockEntity.OUTPUT_CAPACITY);
        MutableComponent rate = Component.translatable(KEY + "rate", String.format(java.util.Locale.ROOT, "%.1f", well.rate()));
        MutableComponent size = deposit.exists()
            ? Component.translatable(KEY + "deposit", deposit.capacityBuckets(), deposit.remainingMb())
            : Component.translatable(KEY + "no_deposit");
        return List.of(tank, rate, size);
    }

    @Override
    public int getPassiveRefreshTicks() {
        return 20;
    }
}
