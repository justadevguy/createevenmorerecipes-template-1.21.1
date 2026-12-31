package com.more_recipes.even_more_recipes.measuring.panel;

import java.util.List;
import java.util.Locale;

import com.more_recipes.even_more_recipes.measuring.InstrumentBlockEntity.Reading;
import com.more_recipes.even_more_recipes.measuring.InstrumentSource;
import com.simibubi.create.content.kinetics.gauge.SpeedGaugeBlockEntity;
import com.simibubi.create.content.kinetics.gauge.StressGaugeBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * What a panel can read from a block: any of our instruments and panels, Create's Speedometer and Stressometer, and
 * otherwise anything with a comparator or redstone output. No network walk, one block lookup.
 */
public final class Readings {

    private Readings() {}

    /** Whether the Calibration Key can pick this block up. */
    public static boolean readable(Level level, BlockPos pos) {
        BlockEntity be = level.getBlockEntity(pos);
        BlockState state = level.getBlockState(pos);
        return be instanceof InstrumentSource || be instanceof SpeedGaugeBlockEntity
            || be instanceof StressGaugeBlockEntity || state.hasAnalogOutputSignal() || state.isSignalSource();
    }

    /** The reading of the block at {@code pos}; null when unloaded or nothing readable is there. */
    public static Reading read(Level level, BlockPos pos) {
        if (!level.isLoaded(pos) || !readable(level, pos))
            return null;
        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof InstrumentSource source)
            return source.reading();
        if (be instanceof SpeedGaugeBlockEntity gauge) {
            float speed = Math.abs(gauge.getSpeed());
            return plain(Math.min(1, speed / 256), String.format(Locale.ROOT, "%.0f", speed));
        }
        if (be instanceof StressGaugeBlockEntity gauge) {
            float capacity = gauge.getNetworkCapacity();
            float usage = gauge.getSpeed() == 0 || capacity <= 0 ? 0 : Math.min(1, gauge.getNetworkStress() / capacity);
            return plain(usage, Math.round(usage * 100) + "%");
        }
        BlockState state = level.getBlockState(pos);
        int signal = 0;
        if (state.hasAnalogOutputSignal())
            signal = state.getAnalogOutputSignal(level, pos);
        else
            for (Direction side : Direction.values())
                signal = Math.max(signal, state.getSignal(level, pos, side));
        return plain(signal / 15f, String.valueOf(signal));
    }

    private static Reading plain(float dial, String readout) {
        int comparator = dial <= 0 ? 0 : Math.max(1, Math.min(15, Math.round(dial * 15)));
        return new Reading(dial, readout, comparator, comparator > 0, false, List.of());
    }
}
