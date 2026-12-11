package com.more_recipes.even_more_recipes.utility_alloys.heater;

import java.util.List;

import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/**
 * Display Source for the Kinetic Induction Heater: reports Idle / Too slow / Heated / Superheated.
 */
public class InductionHeaterDisplaySource extends DisplaySource {

    @Override
    public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
        if (!(context.getSourceBlockEntity() instanceof InductionHeaterBlockEntity be))
            return EMPTY;
        HeatLevel heat = be.getBlockState().hasProperty(BlazeBurnerBlock.HEAT_LEVEL)
            ? be.getBlockState().getValue(BlazeBurnerBlock.HEAT_LEVEL)
            : HeatLevel.NONE;
        MutableComponent line = switch (heat) {
            case SEETHING -> Component.translatable("createevenmorerecipes.induction_heater.status.superheated");
            case KINDLED, FADING, SMOULDERING -> Component.translatable("createevenmorerecipes.induction_heater.status.heated");
            case NONE -> Math.abs(be.getSpeed()) > 0
                ? Component.translatable("createevenmorerecipes.induction_heater.status.too_slow")
                : Component.translatable("createevenmorerecipes.induction_heater.status.idle");
        };
        return List.of(line);
    }

    @Override
    protected String getTranslationKey() {
        return "induction_heater";
    }
}
