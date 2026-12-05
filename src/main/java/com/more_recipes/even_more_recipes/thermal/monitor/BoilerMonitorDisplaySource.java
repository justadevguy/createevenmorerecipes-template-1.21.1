package com.more_recipes.even_more_recipes.thermal.monitor;

import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;
import com.simibubi.create.foundation.gui.ModularGuiLineBuilder;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/**
 * What a Display Link on a Boiler Monitor shows. Its Show setting picks one of:
 * <ul>
 * <li>Everything: level, the heat / water / size limits, engines and stress output, and what limits the boiler;</li>
 * <li>Level only: "Level 12 / 18" (or "Passive" / "No engines");</li>
 * <li>Limiting factor only: "Limited by: Water".</li>
 * </ul>
 */
public class BoilerMonitorDisplaySource extends DisplaySource {

    private static final String KEY = "createevenmorerecipes.display_source.boiler_monitor.";
    private static final String GOGGLE_KEY = "createevenmorerecipes.boiler_monitor.";

    @Override
    public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
        if (!(context.getSourceBlockEntity() instanceof BoilerMonitorBlockEntity monitor))
            return EMPTY;
        BoilerReport report = monitor.report();
        if (report == null)
            return List.of(Component.translatable(KEY + "no_tank"));

        int mode = context.sourceConfig().getInt("Mode");
        List<MutableComponent> lines = new ArrayList<>();
        if (mode != 2)
            lines.add(level(report));
        if (mode == 0) {
            lines.add(Component.translatable(KEY + "limits", report.heat(), report.waterLimit(), report.sizeLimit()));
            lines.add(Component.translatable(KEY + "engines", report.engines(),
                CreateLang.number(report.stress()).translate("generic.unit.stress").component()));
        }
        if (mode != 1)
            lines.add(Component.translatable(KEY + "limited_by",
                Component.translatable(GOGGLE_KEY + "limit." + report.limit().key())));
        return lines;
    }

    private static MutableComponent level(BoilerReport report) {
        if (report.limit() == BoilerReport.Limit.NO_ENGINES)
            return Component.translatable(KEY + "no_engines");
        if (report.passive())
            return Component.translatable(KEY + "passive");
        return Component.translatable(KEY + "level", report.level(), BoilerReport.MAX_LEVEL);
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
            .forOptions(List.of(Component.translatable(KEY + "mode.all"), Component.translatable(KEY + "mode.level"),
                Component.translatable(KEY + "mode.limit")))
            .titled(Component.translatable(KEY + "mode")), "Mode");
    }
}
