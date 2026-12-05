package com.more_recipes.even_more_recipes.kinetic.monitor;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.more_recipes.even_more_recipes.kinetic.stats.KineticNetworkStats;
import com.more_recipes.even_more_recipes.kinetic.stats.KineticNetworkStats.Snapshot;
import com.more_recipes.even_more_recipes.kinetic.storage.AccumulatorKind;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;
import com.simibubi.create.foundation.gui.ModularGuiLineBuilder;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/**
 * What a Display Link on a Kinetic Monitor shows. Its Show setting picks one of:
 * <ul>
 * <li>Summary: "Usage 45% (1,843/4,096 su)", "RPM 64", "Sources 2 · Members 37", and "OVERSTRESSED" when it is;</li>
 * <li>Top consumers: the five block types putting the most stress on the network;</li>
 * <li>Accumulators: how many, their charge and their total storage.</li>
 * </ul>
 * It reads the snapshot the monitor takes every second, so a refresh costs nothing.
 */
public class KineticMonitorDisplaySource extends DisplaySource {

    private static final String KEY = "createevenmorerecipes.display_source.kinetic_monitor.";

    @Override
    public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
        if (!(context.getSourceBlockEntity() instanceof KineticMonitorBlockEntity monitor))
            return EMPTY;
        Snapshot s = monitor.snapshot();
        List<MutableComponent> lines = new ArrayList<>();
        switch (context.sourceConfig().getInt("Mode")) {
            case 1 -> {
                if (s.topConsumers().isEmpty())
                    lines.add(Component.translatable(KEY + "no_consumers"));
                int rank = 1;
                for (KineticNetworkStats.Consumer consumer : s.topConsumers())
                    lines.add(Component.literal((rank++) + ". ").append(consumer.block().getName())
                        .append(" " + KineticMonitorBlockEntity.su(consumer.stress()) + " su"));
            }
            case 2 -> {
                lines.add(Component.translatable(KEY + "accumulators", s.accumulators()));
                if (s.accumulators() > 0) {
                    lines.add(Component.translatable(KEY + "stored", KineticMonitorBlockEntity.percent(s.storedFraction()),
                        suMinutes(s.stored())));
                    lines.add(Component.translatable(KEY + "storage", suMinutes(s.storage())));
                }
            }
            default -> {
                lines.add(Component.translatable(KEY + "usage", KineticMonitorBlockEntity.percent(s.usage()),
                    KineticMonitorBlockEntity.su(s.stress()), KineticMonitorBlockEntity.su(s.capacity())));
                lines.add(Component.translatable(KEY + "rpm", String.format(Locale.ROOT, "%.0f", Math.abs(s.rpm()))));
                lines.add(Component.translatable(KEY + "size", s.sources(), s.size()));
                if (s.overstressed())
                    lines.add(Component.translatable(KEY + "overstressed"));
            }
        }
        return lines;
    }

    private static String suMinutes(long stored) {
        return String.format(Locale.ROOT, "%,.0f", AccumulatorKind.suMinutes(stored));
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
            .forOptions(List.of(Component.translatable(KEY + "mode.summary"), Component.translatable(KEY + "mode.consumers"),
                Component.translatable(KEY + "mode.accumulators")))
            .titled(Component.translatable(KEY + "mode")), "Mode");
    }
}
