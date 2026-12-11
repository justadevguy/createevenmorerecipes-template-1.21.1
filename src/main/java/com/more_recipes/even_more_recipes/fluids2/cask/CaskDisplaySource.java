package com.more_recipes.even_more_recipes.fluids2.cask;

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
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * What a Display Link on a cask shows. Its Show setting picks Progress (percent of the run), Time left (in-game days,
 * hours and minutes) or Contents (the filled tanks).
 */
public class CaskDisplaySource extends DisplaySource {

    private static final String KEY = "createevenmorerecipes.display_source.cask.";

    @Override
    public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
        if (!(context.getSourceBlockEntity() instanceof CaskBlockEntity cask))
            return EMPTY;
        CaskCore core = cask.core();
        int mode = context.sourceConfig().getInt("Mode");
        List<MutableComponent> lines = new ArrayList<>();
        if (mode == 2) {
            for (FluidTank tank : core.allTanks())
                if (!tank.isEmpty())
                    lines.add(Component.empty().append(tank.getFluid().getHoverName())
                        .append(" " + FluidFormatter.asString(tank.getFluidAmount(), false)));
            return lines;
        }
        if (!core.isAging()) {
            lines.add(Component.translatable(KEY + "idle"));
            return lines;
        }
        if (mode == 1)
            lines.add(Component.translatable(KEY + "remaining", CaskBlockEntity.duration(core.remainingTicks())));
        else
            lines.add(Component.translatable(KEY + "progress", core.percent()));
        return lines;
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
            .forOptions(List.of(Component.translatable(KEY + "mode.progress"), Component.translatable(KEY + "mode.remaining"),
                Component.translatable(KEY + "mode.contents")))
            .titled(Component.translatable(KEY + "mode")), "Mode");
    }
}
