package com.more_recipes.even_more_recipes.infrastructure.instruments;

import java.util.List;

import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;
import com.simibubi.create.foundation.gui.ModularGuiLineBuilder;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/** What a Display Link on a Pressure Gauge shows: the fluid, "amount / capacity mB", the percent, or all in one line. */
public class PressureGaugeDisplaySource extends DisplaySource {

    private static final String KEY = "createevenmorerecipes.display_source.pressure_gauge.";

    @Override
    public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
        if (!(context.getSourceBlockEntity() instanceof PressureGaugeBlockEntity gauge) || !gauge.hasHost())
            return List.of(Component.translatable(KEY + "no_host"));
        FluidReading r = gauge.reading();
        int mode = context.sourceConfig().getInt("Mode");
        Component fluid = r.fluidName();
        String amounts = r.amount() + " / " + r.capacity() + (r.pipe() ? "" : " mB");
        return switch (mode) {
            case 1 -> List.of(Component.translatable(KEY + "fluid", fluid));
            case 2 -> List.of(Component.translatable(KEY + (r.pipe() ? "pressure" : "amount"), amounts));
            case 3 -> List.of(Component.translatable(KEY + "percent", r.percent()));
            default -> List.of(Component.translatable(KEY + "all", fluid, amounts, r.percent()));
        };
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
            .forOptions(List.of(Component.translatable(KEY + "mode.all"), Component.translatable(KEY + "mode.fluid"),
                Component.translatable(KEY + "mode.amount"), Component.translatable(KEY + "mode.percent")))
            .titled(Component.translatable(KEY + "mode")), "Mode");
    }
}
