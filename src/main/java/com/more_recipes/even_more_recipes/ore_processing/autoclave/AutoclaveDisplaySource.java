package com.more_recipes.even_more_recipes.ore_processing.autoclave;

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

/**
 * What a Display Link on an Autoclave (or Compressed Autoclave) shows. Its Show setting picks one of:
 * <ul>
 * <li>Everything: status, the heat under it, then the input tank and the two output tanks (one line each);</li>
 * <li>Status: a single line, "Running 40%", "Stalled: output full", "Too slow (&lt;64 RPM)", "Needs Ultra heat",
 * "Needs more heat" or "Idle";</li>
 * <li>Fluids: the input and the two output tanks.</li>
 * </ul>
 */
public class AutoclaveDisplaySource extends DisplaySource {

    private static final String KEY = "createevenmorerecipes.display_source.autoclave.";

    @Override
    public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
        if (!(context.getSourceBlockEntity() instanceof AutoclaveBlockEntity autoclave))
            return EMPTY;
        List<MutableComponent> lines = new ArrayList<>();
        int mode = context.sourceConfig().getInt("Mode");
        if (mode != 2)
            lines.add(status(autoclave));
        if (mode == 0)
            lines.add(Component.translatable(KEY + "heat", Component.translatable(
                "createevenmorerecipes.autoclave.heat." + autoclave.heat().key())));
        if (mode != 1) {
            lines.add(tank("input", autoclave.input.getFluid()));
            lines.add(tank("output", autoclave.outputA.getFluid()));
            lines.add(tank("output", autoclave.outputB.getFluid()));
        }
        return lines;
    }

    private static MutableComponent status(AutoclaveBlockEntity autoclave) {
        return switch (autoclave.state()) {
            case RUNNING -> Component.translatable(KEY + "running", autoclave.progressPercent());
            case STALLED -> Component.translatable(KEY + "stalled");
            case TOO_SLOW -> Component.translatable(KEY + "too_slow", AutoclaveBlockEntity.MIN_RPM);
            case NEEDS_HEAT -> Component.translatable(KEY + (autoclave.needsUltra() ? "needs_ultra" : "needs_heat"));
            case IDLE -> Component.translatable(KEY + "idle");
        };
    }

    private static MutableComponent tank(String label, FluidStack fluid) {
        MutableComponent line = Component.translatable(KEY + label).append(" ");
        if (fluid.isEmpty())
            return line.append(Component.translatable(KEY + "empty"));
        return line.append(fluid.getHoverName()).append(" " + FluidFormatter.asString(fluid.getAmount(), false));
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
