package com.more_recipes.even_more_recipes.utility_alloys.quench;

import java.util.List;

import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/**
 * Display Source for the Tempering Bath.
 */
public class TemperingBathDisplaySource extends DisplaySource {

    @Override
    public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
        if (!(context.getSourceBlockEntity() instanceof TemperingBathBlockEntity be))
            return EMPTY;
        MutableComponent line = switch (be.state()) {
            case RUNNING -> Component.translatable("createevenmorerecipes.tempering_bath.status.running", be.progressPercent());
            case TOO_SLOW -> Component.translatable("createevenmorerecipes.tempering_bath.status.too_slow");
            case STALLED -> Component.translatable("createevenmorerecipes.tempering_bath.status.stalled");
            case IDLE, NEEDS_HEAT -> Component.translatable("createevenmorerecipes.tempering_bath.status.idle");
        };
        return List.of(line);
    }

    @Override
    protected String getTranslationKey() {
        return "tempering_bath";
    }
}
