package com.more_recipes.even_more_recipes.industry.distillation;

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
 * What a Display Link on a Distillation Column's base shows. Its Show setting picks one of:
 * <ul>
 * <li>Everything: status, the heat under the base, the tower height ({@code n / 8}), the reflux bonus, the input tank,
 * then one line per level;</li>
 * <li>Status: a single line, "Distilling 40%", "Stalled: a level is full", "Needs heat" or "Idle";</li>
 * <li>Tanks: the input tank and the tank of every level (level 1 is the one just above the base).</li>
 * </ul>
 */
public class DistillationDisplaySource extends DisplaySource {

    private static final String KEY = "createevenmorerecipes.display_source.distillation_column.";

    @Override
    public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
        if (!(context.getSourceBlockEntity() instanceof DistillationColumnBlockEntity column))
            return EMPTY;
        List<MutableComponent> lines = new ArrayList<>();
        int mode = context.sourceConfig().getInt("Mode");
        if (mode != 2)
            lines.add(status(column));
        if (mode == 0) {
            if (column.needsCold())
                lines.add(Component.translatable(KEY + "cold", Component.translatable(
                    "createevenmorerecipes.cold." + column.cold().key())));
            else
                lines.add(Component.translatable(KEY + "heat", Component.translatable(
                    "createevenmorerecipes.autoclave.heat." + column.heat().key())));
            lines.add(Component.translatable(KEY + "height", column.levels(), DistillingRecipe.MAX_LEVELS));
            lines.add(Component.translatable(KEY + "reflux", Math.round(column.refluxBonus() * 100)));
        }
        if (mode != 1) {
            lines.add(Component.translatable(KEY + "input").append(" ").append(fluid(column.input.getFluid())));
            for (int k = 1; k <= column.levels(); k++) {
                FluidTank tank = column.levelTank(k);
                lines.add(Component.translatable(KEY + "level", k).append(" ")
                    .append(tank == null ? Component.translatable(KEY + "empty") : fluid(tank.getFluid())));
            }
        }
        return lines;
    }

    private static MutableComponent status(DistillationColumnBlockEntity column) {
        return switch (column.state()) {
            case RUNNING -> Component.translatable(KEY + "running", column.progressPercent());
            case STALLED -> Component.translatable(KEY + "stalled");
            case NEEDS_HEAT -> Component.translatable(KEY + (column.needsCold() ? "needs_cold" : column.needsVacuum() ? "needs_vacuum" : "needs_heat"));
            case IDLE -> Component.translatable(KEY + "idle");
        };
    }

    private static MutableComponent fluid(FluidStack fluid) {
        if (fluid.isEmpty())
            return Component.translatable(KEY + "empty");
        return fluid.getHoverName().copy().append(" " + FluidFormatter.asString(fluid.getAmount(), false));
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
                Component.translatable(KEY + "mode.tanks")))
            .titled(Component.translatable(KEY + "mode")), "Mode");
    }
}
