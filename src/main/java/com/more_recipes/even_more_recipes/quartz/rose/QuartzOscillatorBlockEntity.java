package com.more_recipes.even_more_recipes.quartz.rose;

import java.util.List;

import com.simibubi.create.content.redstone.diodes.BrassDiodeScrollSlot;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsBoard;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsFormatter;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * The Quartz Oscillator's block entity: a period of 2 to 1200 ticks (scroll value; the value box offers 2-60 ticks or
 * 1-60 seconds). It pulses the front for exactly 1 tick whenever {@code gameTime % period == 0}, so all oscillators of
 * the same period stay in step. Server only; a tick that changes nothing costs one modulo.
 */
public class QuartzOscillatorBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int MIN_PERIOD = 2, MAX_PERIOD = 1200, DEFAULT_PERIOD = 20;

    private ScrollValueBehaviour period;

    public QuartzOscillatorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        period = new PeriodBehaviour(this, new BrassDiodeScrollSlot());
        period.between(MIN_PERIOD, MAX_PERIOD);
        period.withFormatter(QuartzOscillatorBlockEntity::format);
        behaviours.add(period);
    }

    public int period() {
        return Math.max(MIN_PERIOD, period.getValue());
    }

    /** 20 -> "1s", 30 -> "30t". */
    public static String format(int ticks) {
        return ticks >= 20 && ticks % 20 == 0 ? ticks / 20 + "s" : ticks + "t";
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        BlockState state = getBlockState();
        if (state.getBlock() instanceof QuartzOscillatorBlock block)
            block.setPulse(level, worldPosition, state, level.getGameTime() % period() == 0);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        int p = period();
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.quartz_oscillator.goggles.title")));
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.quartz_oscillator.goggles.period",
            Component.literal(format(p) + " (" + p + " ticks)").withStyle(ChatFormatting.AQUA)).withStyle(ChatFormatting.GRAY)));
        if (level != null) {
            long next = p - level.getGameTime() % p;
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.quartz_oscillator.goggles.next",
                Component.literal(String.valueOf(next)).withStyle(ChatFormatting.AQUA)).withStyle(ChatFormatting.DARK_GRAY)));
        }
        return true;
    }

    /** Two rows in the value box: 2-60 ticks, then 1-60 seconds. */
    private static class PeriodBehaviour extends ScrollValueBehaviour {

        PeriodBehaviour(SmartBlockEntity be, ValueBoxTransform slot) {
            super(Component.translatable("createevenmorerecipes.quartz_oscillator.period"), be, slot);
            value = DEFAULT_PERIOD;
        }

        @Override
        public ValueSettingsBoard createBoard(Player player, BlockHitResult hitResult) {
            return new ValueSettingsBoard(label, 60, 10, CreateLang.translatedOptions("generic.unit", "ticks", "seconds"),
                new ValueSettingsFormatter(this::formatSettings));
        }

        @Override
        public void setValueSettings(Player player, ValueSettings settings, boolean ctrlHeld) {
            int v = settings.value();
            int next = settings.row() == 0 ? Math.max(MIN_PERIOD, v) : Math.max(1, v) * 20;
            if (!settings.equals(getValueSettings()))
                playFeedbackSound(this);
            setValue(next);
        }

        @Override
        public ValueSettings getValueSettings() {
            return value > 60 ? new ValueSettings(1, Math.min(60, Math.round(value / 20f))) : new ValueSettings(0, value);
        }

        private MutableComponent formatSettings(ValueSettings settings) {
            return settings.row() == 0 ? Component.literal(Math.max(MIN_PERIOD, settings.value()) + "t")
                : Component.literal(Math.max(1, settings.value()) + "s");
        }
    }
}
