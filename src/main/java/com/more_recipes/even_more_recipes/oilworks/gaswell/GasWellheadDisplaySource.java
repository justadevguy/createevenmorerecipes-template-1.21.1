package com.more_recipes.even_more_recipes.oilworks.gaswell;

import java.util.List;
import java.util.Locale;

import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/** What a Display Link on a Gas Wellhead shows: the gas in its tank, the rate and what is left in the pocket. */
public class GasWellheadDisplaySource extends DisplaySource {

    private static final String KEY = "createevenmorerecipes.display_source.gas_wellhead.";

    @Override
    public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
        if (!(context.getSourceBlockEntity() instanceof GasWellheadBlockEntity well))
            return EMPTY;
        Component gas = well.tank().isEmpty() ? Component.translatable(KEY + "empty") : well.tank().getFluid().getHoverName();
        MutableComponent tank = Component.translatable(KEY + "tank", gas, well.tank().getFluidAmount(), GasWellheadBlockEntity.CAPACITY);
        MutableComponent rate = Component.translatable(KEY + "rate", String.format(Locale.ROOT, "%.1f", well.rate()));
        long pocket = well.reportedGas();
        MutableComponent left = pocket > 0 ? Component.translatable(KEY + "pocket", pocket)
            : Component.translatable(KEY + (pocket < 0 ? "depleted" : "no_pocket"));
        return List.of(tank, rate, left);
    }

    @Override
    public int getPassiveRefreshTicks() {
        return 20;
    }
}
