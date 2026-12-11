package com.more_recipes.even_more_recipes.utility_alloys.hearth;

import java.util.List;

import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/**
 * Display Source for the Alloy Hearth.
 */
public class AlloyHearthDisplaySource extends DisplaySource {

    @Override
    public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
        if (!(context.getSourceBlockEntity() instanceof AlloyHearthBlockEntity be))
            return EMPTY;
        MutableComponent line = switch (be.state()) {
            case RUNNING -> Component.translatable("createevenmorerecipes.alloy_hearth.status.running", be.progressPercent());
            case TOO_SLOW -> Component.translatable("createevenmorerecipes.alloy_hearth.status.too_slow");
            case NEEDS_HEAT -> Component.translatable("createevenmorerecipes.alloy_hearth.status.needs_heat");
            case STALLED -> Component.translatable("createevenmorerecipes.alloy_hearth.status.stalled");
            case IDLE -> Component.translatable("createevenmorerecipes.alloy_hearth.status.idle");
        };
        return List.of(line);
    }

    @Override
    protected String getTranslationKey() {
        return "alloy_hearth";
    }
}
