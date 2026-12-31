package com.more_recipes.even_more_recipes.logistics2.fluid;

import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.source.SingleLineDisplaySource;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/**
 * A Display Link on a Fluid Packager, Tank Port or Tank Level Gauge shows the tank it reads:
 * "Lava 12,000 / 16,000 mB (75%)", or "Empty".
 */
public class TankDisplaySource extends SingleLineDisplaySource {

    @Override
    protected MutableComponent provideLine(DisplayLinkContext context, DisplayTargetStats stats) {
        if (!(context.getSourceBlockEntity() instanceof TankReadout readout))
            return EMPTY_LINE.copy();
        TankReadout.Reading reading = TankReadout.read(readout.tank());
        if (reading.capacity() <= 0)
            return EMPTY_LINE.copy();
        if (reading.fluid().isEmpty())
            return Component.translatable("createevenmorerecipes.canister_packager.empty");
        return Component.translatable("createevenmorerecipes.display_source.tank_level.line", reading.fluid().getHoverName(),
            TankReadout.mb(reading.amount()), TankReadout.mb(reading.capacity()), reading.percent());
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
