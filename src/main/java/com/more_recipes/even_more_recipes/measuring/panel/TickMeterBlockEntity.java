package com.more_recipes.even_more_recipes.measuring.panel;

import com.more_recipes.even_more_recipes.measuring.InstrumentBlockEntity.Reading;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** The server's average milliseconds per tick (50 is the budget of 20 ticks a second). Lamp and signal when over it. */
public class TickMeterBlockEntity extends PanelBlockEntity {

    public TickMeterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 0);
    }

    @Override
    protected Reading measure() {
        if (!(level instanceof ServerLevel server))
            return Reading.EMPTY;
        double millis = server.getServer().getAverageTickTimeNanos() / 1_000_000.0;
        int shown = (int) Math.round(millis);
        double tps = Math.min(20, 1000 / Math.max(millis, 0.001));
        boolean lagging = millis > 50;
        float share = (float) Math.min(1, millis / 50);
        return new Reading(share, shown + "ms", Math.round(share * 15), lagging, lagging,
            List.of(line("mspt", shown), line("tps", String.format(Locale.ROOT, "%.1f", tps))));
    }
}
