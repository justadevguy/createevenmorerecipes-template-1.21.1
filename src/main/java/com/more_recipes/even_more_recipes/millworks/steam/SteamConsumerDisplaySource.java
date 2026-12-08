package com.more_recipes.even_more_recipes.millworks.steam;

import java.util.List;

import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;
import com.simibubi.create.foundation.gui.ModularGuiLineBuilder;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/** What a Display Link on a Steam Hammer or Steam Turbine shows: its steam power, or its strokes per minute / SU. */
public class SteamConsumerDisplaySource extends DisplaySource {

    private static final String KEY = "createevenmorerecipes.display_source.steam_consumer.";

    @Override
    public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
        if (!(context.getSourceBlockEntity() instanceof SteamConsumerInfo info))
            return EMPTY;
        if (context.sourceConfig().getInt("Mode") == 1)
            return List.of(Component.translatable(KEY + (info.isHammer() ? "strokes" : "capacity"), info.output()));
        return List.of(Component.translatable(KEY + "power", VerticalBoilerBlockEntity.trim(info.steamPower())));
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
            .forOptions(List.of(Component.translatable(KEY + "mode.power"), Component.translatable(KEY + "mode.output")))
            .titled(Component.translatable(KEY + "mode")), "Mode");
    }
}
