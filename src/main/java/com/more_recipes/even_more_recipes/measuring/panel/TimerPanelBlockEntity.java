package com.more_recipes.even_more_recipes.measuring.panel;

import java.util.List;

import com.more_recipes.even_more_recipes.measuring.InstrumentBlockEntity.Reading;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A sensor panel that signals once something has lasted a settable time: the needle is the time against the limit, the
 * lamp and redstone signal come on at the limit. An empty hand steps the limit through {@link #limits()}.
 */
public abstract class TimerPanelBlockEntity extends SensorPanelBlockEntity {

    private int step;

    protected TimerPanelBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean fluids, int defaultStep) {
        super(type, pos, state, fluids);
        this.step = defaultStep;
    }

    /** The limits in seconds an empty hand steps through. */
    public abstract int[] limits();

    /** Ticks the watched condition has lasted, or -1 when there is nothing to watch. */
    protected abstract long lastedTicks();

    /** Lang key suffix of the state line. */
    protected abstract String stateKey(boolean tripped);

    @Override
    public boolean onEmptyHandUse(Player player) {
        if (level != null && !level.isClientSide) {
            step = (step + 1) % limits().length;
            setChanged();
            refresh();
        }
        return true;
    }

    @Override
    protected Reading measure() {
        int limit = limits()[Math.floorMod(step, limits().length)];
        long lasted = lastedTicks();
        if (lasted < 0)
            return new Reading(0, "--", 0, false, false, List.of(line("nothing"), line("limit", limit)));
        int seconds = (int) Math.min(limit, lasted / 20);
        boolean tripped = seconds >= limit;
        float dial = (float) seconds / limit;
        int comparator = tripped ? 15 : (int) (dial * 14);
        return new Reading(dial, seconds + "s", comparator, tripped, tripped,
            List.of(line(stateKey(tripped), seconds), line("limit", limit)));
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.putInt("Step", step);
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        if (compound.contains("Step"))
            step = compound.getInt("Step");
        super.read(compound, registries, clientPacket);
    }
}
