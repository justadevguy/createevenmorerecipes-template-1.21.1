package com.more_recipes.even_more_recipes.measuring;

import java.util.List;
import java.util.Locale;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Overstress Alarm: while its network is overstressed its lamp is lit, it gives a redstone signal and rings every
 * {@value #RING_TICKS} ticks. It counts the trips and remembers the in-game time of the last one; a click with an
 * empty hand clears both. The comparator reads the number of trips (up to 15).
 */
public class OverstressAlarmBlockEntity extends InstrumentBlockEntity {

    public static final int RING_TICKS = 60;

    private boolean tripped;
    private int trips;
    private long lastTrip = -1; // day time of the last trip, -1 when none

    public OverstressAlarmBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public int trips() {
        return trips;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        boolean overstressed = hasNetwork() && isOverStressed();
        if (overstressed != tripped) {
            tripped = overstressed;
            if (overstressed) {
                trips++;
                lastTrip = level.getDayTime();
                ring();
            }
            setChanged();
            refresh();
        } else if (tripped && level.getGameTime() % RING_TICKS == 0) {
            ring();
        }
    }

    private void ring() {
        level.playSound(null, worldPosition, SoundEvents.BELL_BLOCK, SoundSource.BLOCKS, 1.5f, 1f);
    }

    @Override
    public boolean onEmptyHandUse(Player player) {
        if (level != null && !level.isClientSide) {
            trips = 0;
            lastTrip = -1;
            setChanged();
            refresh();
        }
        return true;
    }

    @Override
    protected Reading measure() {
        String last = lastTrip < 0 ? "-" : String.format(Locale.ROOT, "%02d:%02d", (lastTrip / 1000 + 6) % 24,
            (lastTrip % 1000) * 60 / 1000);
        return new Reading(Float.NaN, Integer.toString(trips), Math.min(15, trips), tripped, tripped, List.of(
            line(tripped ? "overstressed" : "normal"),
            line("trips", value(Integer.toString(trips))),
            lastTrip < 0 ? line("never") : line("last_trip", value(Long.toString(lastTrip / 24000 + 1)), value(last))));
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.putBoolean("Tripped", tripped);
        compound.putInt("Trips", trips);
        compound.putLong("LastTrip", lastTrip);
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        tripped = compound.getBoolean("Tripped");
        trips = compound.getInt("Trips");
        lastTrip = compound.contains("LastTrip") ? compound.getLong("LastTrip") : -1;
        super.read(compound, registries, clientPacket);
    }
}
