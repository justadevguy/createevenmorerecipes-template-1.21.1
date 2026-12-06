package com.more_recipes.even_more_recipes.foundry.pyrometer;

import java.util.List;

import com.more_recipes.even_more_recipes.foundry.heat.TemperatureSource;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;
import com.simibubi.create.foundation.gui.ModularGuiLineBuilder;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/** What a Display Link on a Pyrometer shows: the temperature, the band, or both on one line ("1234 C (Blasting)"). */
public class PyrometerDisplaySource extends DisplaySource {

    private static final String KEY = "createevenmorerecipes.display_source.pyrometer.";

    @Override
    public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
        if (!(context.getSourceBlockEntity() instanceof PyrometerBlockEntity pyrometer))
            return EMPTY;
        TemperatureSource source = pyrometer.source();
        if (source == null)
            return List.of(Component.translatable(KEY + "no_source"));
        int mode = context.sourceConfig().getInt("Mode");
        Component band = Component.translatable(source.band().langKey());
        return switch (mode) {
            case 1 -> List.of(Component.translatable(KEY + "band", band));
            case 2 -> List.of(Component.translatable(KEY + "both", source.temperature(), band));
            default -> List.of(Component.translatable(KEY + "temperature", source.temperature()));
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
            .forOptions(List.of(Component.translatable(KEY + "mode.temperature"), Component.translatable(KEY + "mode.band"),
                Component.translatable(KEY + "mode.both")))
            .titled(Component.translatable(KEY + "mode")), "Mode");
    }
}
