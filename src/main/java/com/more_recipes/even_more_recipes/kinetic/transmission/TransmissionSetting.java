package com.more_recipes.even_more_recipes.kinetic.transmission;

import java.util.function.IntFunction;

import com.google.common.collect.ImmutableList;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsBoard;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsFormatter;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;

/**
 * A value box with one integer in {@code [min, max]}, shown through a text function. Create's own board always
 * starts at 0 (and calls 0 "Any"), so the board runs from 0 to {@code max - min} and this shifts it.
 */
public class TransmissionSetting extends ScrollValueBehaviour {

    private final int offset;
    private final int milestone;
    private final IntFunction<String> text;

    public TransmissionSetting(Component label, SmartBlockEntity be, ValueBoxTransform slot, int min, int max, int milestone,
                               int defaultValue, IntFunction<String> text) {
        super(label, be, slot);
        this.offset = min;
        this.milestone = milestone;
        this.text = text;
        between(min, max);
        withFormatter(text::apply);
        value = defaultValue;
    }

    @Override
    public ValueSettingsBoard createBoard(Player player, BlockHitResult hitResult) {
        return new ValueSettingsBoard(label, max - offset, milestone, ImmutableList.of(label),
            new ValueSettingsFormatter(settings -> Component.literal(text.apply(settings.value() + offset))));
    }

    @Override
    public void setValueSettings(Player player, ValueSettings settings, boolean ctrlDown) {
        if (settings.equals(getValueSettings()))
            return;
        setValue(settings.value() + offset);
        playFeedbackSound(this);
    }

    @Override
    public ValueSettings getValueSettings() {
        return new ValueSettings(0, value - offset);
    }
}
