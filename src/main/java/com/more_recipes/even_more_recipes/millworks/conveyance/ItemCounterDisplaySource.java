package com.more_recipes.even_more_recipes.millworks.conveyance;

import java.util.List;

import com.more_recipes.even_more_recipes.util.DisplayModes;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;
import com.simibubi.create.foundation.gui.ModularGuiLineBuilder;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/** What a Display Link on an Item Counter shows: the total, or the items per minute (a rolling 60 seconds). */
public class ItemCounterDisplaySource extends DisplaySource {

    private static final String KEY = "createevenmorerecipes.display_source.item_counter.";

    @Override
    public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
        if (!(context.getSourceBlockEntity() instanceof ItemCounterBlockEntity counter))
            return EMPTY;
        if (context.sourceConfig().getInt("Mode") == 1)
            return List.of(Component.translatable(KEY + "per_minute", counter.perMinute()));
        return List.of(Component.translatable(KEY + "total", counter.total()));
    }

    @Override
    public int getPassiveRefreshTicks() {
        return 20;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void initConfigurationWidgets(DisplayLinkContext context, ModularGuiLineBuilder builder, boolean isFirstLine) {
        DisplayModes.addModeInput(builder, isFirstLine, KEY, "total", "per_minute");
    }
}
