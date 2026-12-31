package com.more_recipes.even_more_recipes.measuring.panel;

import com.more_recipes.even_more_recipes.measuring.InstrumentBlockEntity.Reading;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** The time of day on a 24 hour dial, the day count and the moon. Signals at night. */
public class DayMoonDialBlockEntity extends PanelBlockEntity {

    public DayMoonDialBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 0);
    }

    @Override
    protected Reading measure() {
        long total = level.getDayTime();
        long day = total / 24000;
        int ticks = (int) (total % 24000);
        // Tick 0 is 06:00.
        int minutes = (int) ((ticks + 6000L) % 24000 * 60 / 1000);
        String clock = String.format(Locale.ROOT, "%02d:%02d", minutes / 60, minutes % 60);
        int phase = level.getMoonPhase();
        boolean night = ticks >= 13000 && ticks < 23000;
        // The clock face only changes in ten-minute steps, so it does not resync every few ticks.
        String shown = clock.substring(0, 4) + "0";
        return new Reading((minutes / 10 * 10) / 1440f, shown + "\n" + day, phase + 1, night, night,
            List.of(line("clock", shown), line("day", day), line("moon." + phase)));
    }
}
