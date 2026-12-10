package com.more_recipes.even_more_recipes.oilworks.fuel;

import java.util.List;

import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;
import com.simibubi.create.foundation.gui.ModularGuiLineBuilder;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.fluids.FluidStack;

/** What a Display Link on a Fuel Pump shows: fuel and amount, or just the fill percentage. */
public class FuelPumpDisplaySource extends DisplaySource {

    private static final String KEY = "createevenmorerecipes.display_source.fuel_pump.";

    @Override
    public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
        if (!(context.getSourceBlockEntity() instanceof FuelPumpBlockEntity pump))
            return EMPTY;
        FluidStack fluid = pump.fluid();
        int percent = fluid.getAmount() * 100 / FuelPumpBlockEntity.CAPACITY;
        if (context.sourceConfig().getInt("Mode") == 1)
            return List.of(Component.translatable(KEY + "percent", percent));
        if (fluid.isEmpty())
            return List.of(Component.translatable(KEY + "empty"));
        return List.of(Component.translatable(KEY + "amount", fluid.getHoverName(), fluid.getAmount(),
            FuelPumpBlockEntity.CAPACITY));
    }

    @Override
    public int getPassiveRefreshTicks() {
        return 20;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void initConfigurationWidgets(DisplayLinkContext context, ModularGuiLineBuilder builder, boolean isFirstLine) {
        if (isFirstLine)
            return;
        builder.addSelectionScrollInput(0, 120, (si, label) -> si
            .forOptions(List.of(Component.translatable(KEY + "mode.amount"), Component.translatable(KEY + "mode.percent")))
            .titled(Component.translatable(KEY + "mode")), "Mode");
    }
}
