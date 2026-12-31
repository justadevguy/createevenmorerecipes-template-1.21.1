package com.more_recipes.even_more_recipes.measuring;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Load Meter: the network's spare stress capacity (SU) in big digits. Comparator: spare share of capacity x 15. */
public class LoadMeterBlockEntity extends InstrumentBlockEntity {

    public LoadMeterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected Reading measure() {
        float capacity = networkCapacity();
        float spare = isOverStressed() ? 0 : Math.max(0, capacity - networkStress());
        int level = capacity > 0 ? scale(spare / capacity) : 0;
        return new Reading(Float.NaN, compact(spare), level, false, false, List.of(
            line("spare", value(su(spare))),
            line("load", value(su(networkStress())), value(su(capacity)))));
    }
}
