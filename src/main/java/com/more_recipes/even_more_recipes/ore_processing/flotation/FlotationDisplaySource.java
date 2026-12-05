package com.more_recipes.even_more_recipes.ore_processing.flotation;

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
 * What a Display Link on a Flotation Cell (or Compressed Flotation Cell) shows. Its Show setting picks one of:
 * <ul>
 * <li>Everything: status, input tank, then the two output tanks (one line each);</li>
 * <li>Status: a single line, "Running 40%", "Stalled: output full", "No air" or "Idle";</li>
 * <li>Fluids: the input and the two output tanks.</li>
 * </ul>
 */
public class FlotationDisplaySource extends DisplaySource {

    private static final String KEY = "createevenmorerecipes.display_source.flotation_cell.";

    @Override
    public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
        if (!(context.getSourceBlockEntity() instanceof FlotationCellBlockEntity cell))
            return EMPTY;
        List<MutableComponent> lines = new ArrayList<>();
        int mode = context.sourceConfig().getInt("Mode");
        if (mode != 2)
            lines.add(status(cell));
        if (mode != 1) {
            lines.add(tank("input", cell.input.getFluid()));
            lines.add(tank("output", cell.outputA.getFluid()));
            lines.add(tank("output", cell.outputB.getFluid()));
        }
        return lines;
    }

    private static MutableComponent status(FlotationCellBlockEntity cell) {
        return switch (cell.state()) {
            case RUNNING -> Component.translatable(KEY + "running", cell.progressPercent());
            case STALLED -> Component.translatable(KEY + "stalled");
            case NO_AIR -> Component.translatable(KEY + "no_air");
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
