package com.more_recipes.even_more_recipes.measuring.panel;

import java.util.List;

import com.more_recipes.even_more_recipes.measuring.InstrumentBlockEntity.Reading;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Reads the signal of the block behind it (or the redstone reaching it) and keeps the lowest and highest it has seen.
 * The needle is the live signal, the two marks the extremes; the comparator reads the highest. An empty hand resets.
 */
public class PeakHoldDialBlockEntity extends PanelBlockEntity {

    private int low = -1, high = -1;

    public PeakHoldDialBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 0);
    }

    @Override
    public float[] markers() {
        String[] parts = reading().readout().split("-");
        if (parts.length != 2)
            return new float[0];
        try {
            return new float[] { Integer.parseInt(parts[0]) / 15f, Integer.parseInt(parts[1]) / 15f };
        } catch (NumberFormatException e) {
            return new float[0];
        }
    }

    @Override
    public boolean onEmptyHandUse(Player player) {
        if (level != null && !level.isClientSide) {
            low = high = -1;
            setChanged();
            refresh();
        }
        return true;
    }

    private int signal() {
        Direction back = getBlockState().getValue(PanelBlock.FACING).getOpposite();
        Reading behind = Readings.read(level, worldPosition.relative(back));
        return Math.max(behind == null ? 0 : behind.comparator(), level.getBestNeighborSignal(worldPosition));
    }

    @Override
    protected Reading measure() {
        int now = signal();
        if (low < 0 || now < low) {
            low = now;
            setChanged();
        }
        if (now > high) {
            high = now;
            setChanged();
        }
        return new Reading(now / 15f, low + "-" + high, high, false, false,
            List.of(line("now", now), line("low", low), line("high", high)));
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.putInt("Low", low);
        compound.putInt("High", high);
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        low = compound.contains("Low") ? compound.getInt("Low") : -1;
        high = compound.contains("High") ? compound.getInt("High") : -1;
        super.read(compound, registries, clientPacket);
    }
}
