package com.more_recipes.even_more_recipes.measuring.panel;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.measuring.InstrumentBlockEntity.Reading;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Up to four linked readings in a 2 by 2 grid. The comparator reads the highest of them. */
public class InstrumentPanelBlockEntity extends PanelBlockEntity {

    public InstrumentPanelBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 4);
    }

    @Override
    public int slotAt(float u, float v) {
        return (u < .5f ? 0 : 1) + (v < .5f ? 0 : 2);
    }

    @Override
    protected Reading measure() {
        List<Component> lines = new ArrayList<>();
        int highest = 0;
        boolean output = false;
        for (int slot = 0; slot < slots(); slot++) {
            if (!cell(slot).linked())
                continue;
            lines.add(cellLine(cell(slot)));
            Reading source = sourceOf(slot);
            if (source != null) {
                highest = Math.max(highest, source.comparator());
                output |= source.output();
            }
        }
        if (lines.isEmpty())
            lines.add(line("unlinked"));
        return new Reading(Float.NaN, "", highest, false, output, lines);
    }
}
