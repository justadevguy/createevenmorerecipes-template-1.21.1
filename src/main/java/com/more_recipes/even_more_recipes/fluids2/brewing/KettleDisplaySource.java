package com.more_recipes.even_more_recipes.fluids2.brewing;

import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;
import com.simibubi.create.foundation.gui.ModularGuiLineBuilder;
import com.simibubi.create.foundation.utility.FluidFormatter;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * What a Display Link on a Brewing Kettle (or a Carbonator) shows. Its Show setting picks one of: Everything (status,
 * heat, then the filled tanks), Status (one line) or Fluids (the filled tanks).
 */
public class KettleDisplaySource extends DisplaySource {

    private static final String KEY = "createevenmorerecipes.display_source.brewing_kettle.";

    @Override
    public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
        if (!(context.getSourceBlockEntity() instanceof KettleBlockEntity kettle))
            return EMPTY;
        List<MutableComponent> lines = new ArrayList<>();
        int mode = context.sourceConfig().getInt("Mode");
        if (mode != 2)
            lines.add(status(kettle));
        if (mode == 0 && kettle.heat().level() != com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel.NONE)
            lines.add(Component.translatable(KEY + "heat", Component.translatable(
                "createevenmorerecipes.autoclave.heat." + kettle.heat().key())));
        if (mode != 1) {
            for (FluidTank tank : kettle.inputs)
                if (!tank.isEmpty())
                    lines.add(tank("input", tank.getFluid()));
            if (!kettle.output.isEmpty())
                lines.add(tank("output", kettle.output.getFluid()));
            if (kettle.output2 != null && !kettle.output2.isEmpty())
                lines.add(tank("output", kettle.output2.getFluid()));
        }
        return lines;
    }

    private static MutableComponent status(KettleBlockEntity kettle) {
        return switch (kettle.state()) {
            case RUNNING -> Component.translatable(KEY + "running", kettle.progressPercent());
            case STALLED -> Component.translatable(KEY + "stalled");
            case TOO_SLOW -> Component.translatable(KEY + "too_slow", KettleBlockEntity.MIN_RPM);
            case TOO_WARM -> kettle.conditionText().copy();
            case NEEDS_HEAT -> Component.translatable(KEY + "needs_heat");
            case IDLE -> Component.translatable(KEY + "idle");
        };
    }

    private static MutableComponent tank(String label, FluidStack fluid) {
        return Component.translatable(KEY + label).append(" ").append(fluid.getHoverName())
            .append(" " + FluidFormatter.asString(fluid.getAmount(), false));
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
            .forOptions(List.of(Component.translatable(KEY + "mode.all"), Component.translatable(KEY + "mode.status"),
                Component.translatable(KEY + "mode.fluids")))
            .titled(Component.translatable(KEY + "mode")), "Mode");
    }
}
