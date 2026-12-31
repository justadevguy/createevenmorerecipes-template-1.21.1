package com.more_recipes.even_more_recipes.measuring;

import java.util.List;
import java.util.Locale;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Power Meter: counts the network's stress over time in SU-minutes, what the machines used and what the sources
 * offered, since the last reset (sneak and click with an empty hand). An overstressed network does no work, so only
 * its capacity counts then. Counted once a second while the block is loaded.
 */
public class PowerMeterBlockEntity extends InstrumentBlockEntity {

    public static final int COUNT_TICKS = 20;

    private double used, offered;
    private long seconds;

    public PowerMeterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public double used() {
        return used;
    }

    public double offered() {
        return offered;
    }

    @Override
    public void tick() {
        if (level != null && !level.isClientSide && Math.floorMod(level.getGameTime() + worldPosition.hashCode(), COUNT_TICKS) == 0
            && hasNetwork()) {
            double share = COUNT_TICKS / 1200d;
            if (!isOverStressed())
                used += stress * share;
            offered += capacity * share;
            seconds++;
            setChanged();
        }
        super.tick();
    }

    @Override
    public boolean onEmptyHandUse(Player player) {
        if (!player.isShiftKeyDown())
            return false;
        if (level != null && !level.isClientSide) {
            used = offered = 0;
            seconds = 0;
            setChanged();
            refresh();
        }
        return true;
    }

    @Override
    protected Reading measure() {
        double average = offered > 0 ? used / offered * 100 : 0;
        String time = String.format(Locale.ROOT, "%d:%02d", seconds / 60, seconds % 60);
        return new Reading(Float.NaN, compact(used) + "\n" + compact(offered), scale(usage()), false, false, List.of(
            line("used", value(su(used))),
            line("offered", value(su(offered))),
            line("average", value(String.format(Locale.ROOT, "%.0f%%", average))),
            line("since", value(time))));
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.putDouble("Used", used);
        compound.putDouble("Offered", offered);
        compound.putLong("Seconds", seconds);
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        used = compound.getDouble("Used");
        offered = compound.getDouble("Offered");
        seconds = compound.getLong("Seconds");
        super.read(compound, registries, clientPacket);
    }
}
