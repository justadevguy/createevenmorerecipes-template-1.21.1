package com.more_recipes.even_more_recipes.measuring;

import java.util.function.IntFunction;

import com.google.common.collect.ImmutableList;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsBoard;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsFormatter;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;

/**
 * A value box with two thresholds, one per board row: {@link #value} (row 0) and {@link #second} (row 1), both in
 * {@code [0, max]}.
 */
class BandSetting extends ScrollValueBehaviour {

    int second;
    private final int milestone;
    private final Component firstRow, secondRow;
    private final IntFunction<String> text;

    BandSetting(Component label, SmartBlockEntity be, ValueBoxTransform slot, int max, int milestone, int first, int second,
                Component firstRow, Component secondRow, IntFunction<String> text) {
        super(label, be, slot);
        between(0, max);
        this.value = first;
        this.second = second;
        this.milestone = milestone;
        this.firstRow = firstRow;
        this.secondRow = secondRow;
        this.text = text;
        withFormatter(v -> text.apply(v) + " / " + text.apply(this.second));
    }

    @Override
    public ValueSettingsBoard createBoard(Player player, BlockHitResult hitResult) {
        return new ValueSettingsBoard(label, max, milestone, ImmutableList.of(firstRow, secondRow),
            new ValueSettingsFormatter(settings -> Component.literal(text.apply(settings.value()))));
    }

    @Override
    public void setValueSettings(Player player, ValueSettings settings, boolean ctrlDown) {
        int clamped = Math.max(0, Math.min(max, settings.value()));
        if (settings.row() == 0) {
            if (clamped == value)
                return;
            value = clamped;
        } else {
            if (clamped == second)
                return;
            second = clamped;
        }
        blockEntity.setChanged();
        blockEntity.sendData();
        playFeedbackSound(this);
    }

    @Override
    public void write(CompoundTag nbt, HolderLookup.Provider registries, boolean clientPacket) {
        nbt.putInt("SecondValue", second);
        super.write(nbt, registries, clientPacket);
    }

    @Override
    public void read(CompoundTag nbt, HolderLookup.Provider registries, boolean clientPacket) {
        if (nbt.contains("SecondValue"))
            second = nbt.getInt("SecondValue");
        super.read(nbt, registries, clientPacket);
    }
}
