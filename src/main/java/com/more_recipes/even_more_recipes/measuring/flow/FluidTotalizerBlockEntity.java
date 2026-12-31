package com.more_recipes.even_more_recipes.measuring.flow;

import java.util.List;

import com.more_recipes.even_more_recipes.measuring.InstrumentBlockEntity;
import com.more_recipes.even_more_recipes.measuring.InstrumentBlockEntity.Reading;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Counts every mB that goes through it. A sneaking empty hand clears the count. */
public class FluidTotalizerBlockEntity extends FlowGateBlockEntity {

    private long total;

    public FluidTotalizerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected int allowance() {
        return Integer.MAX_VALUE;
    }

    @Override
    protected void passed(int amount) {
        total += amount;
        setChanged();
    }

    @Override
    public boolean onEmptyHandUse(Player player) {
        if (!player.isShiftKeyDown())
            return false;
        if (level != null && !level.isClientSide) {
            total = 0;
            setChanged();
            refresh();
        }
        return true;
    }

    @Override
    protected Reading measure() {
        // One level per doubling of buckets: under 1 bucket = 0.
        int comparator = Math.min(15, 64 - Long.numberOfLeadingZeros(total / 1000));
        return new Reading(Float.NaN, InstrumentBlockEntity.compact(total) + "\nmB", comparator, false, false,
            List.of(line("total", total)));
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.putLong("Total", total);
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        total = compound.getLong("Total");
        super.read(compound, registries, clientPacket);
    }
}
