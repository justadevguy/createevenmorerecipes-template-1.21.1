package com.more_recipes.even_more_recipes.measuring.panel;

import java.util.List;

import com.more_recipes.even_more_recipes.measuring.InstrumentBlockEntity.Reading;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** A wireless copy of one instrument: its dial or digits, comparator and signal. */
public class RemoteDialBlockEntity extends PanelBlockEntity {

    public RemoteDialBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 1);
    }

    @Override
    protected Reading measure() {
        Cell cell = cell(0);
        if (!cell.linked())
            return new Reading(Float.NaN, "", 0, false, false, List.of(line("unlinked")));
        Reading source = sourceOf(0);
        return new Reading(cell.dial(), cell.readout(), source == null ? 0 : source.comparator(), cell.on(),
            source != null && source.output(), List.of(cellLine(cell)));
    }
}
