package com.more_recipes.even_more_recipes.measuring.panel;

import java.util.Arrays;
import java.util.List;

import com.more_recipes.even_more_recipes.measuring.InstrumentBlockEntity.Reading;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Items per minute on the belt, chute or inventory behind, over a rolling {@value #WINDOW_SECONDS} seconds. An empty
 * hand steps the full scale of the dial; sneaking clears the window.
 */
public class RateMeterBlockEntity extends SensorPanelBlockEntity {

    public static final int WINDOW_SECONDS = 60;
    public static final int[] SCALES = { 60, 120, 600, 1200, 3600 };

    /** Items per second of game time, as a ring (not saved). */
    private final int[] perSecond = new int[WINDOW_SECONDS];
    private long ringSecond = Long.MIN_VALUE;
    private int scale = 2;

    public RateMeterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, false);
    }

    private void advanceRing() {
        long second = level.getGameTime() / 20;
        if (ringSecond != Long.MIN_VALUE) {
            long steps = Math.min(second - ringSecond, WINDOW_SECONDS);
            for (long i = 1; i <= steps; i++)
                perSecond[(int) Math.floorMod(ringSecond + i, (long) WINDOW_SECONDS)] = 0;
        }
        ringSecond = second;
    }

    @Override
    protected void onFlow(ItemStack stack, int count) {
        advanceRing();
        perSecond[(int) Math.floorMod(ringSecond, (long) WINDOW_SECONDS)] += count;
    }

    @Override
    public boolean onEmptyHandUse(Player player) {
        if (level != null && !level.isClientSide) {
            if (player.isShiftKeyDown())
                Arrays.fill(perSecond, 0);
            else
                scale = (scale + 1) % SCALES.length;
            setChanged();
            refresh();
        }
        return true;
    }

    @Override
    protected Reading measure() {
        advanceRing();
        int rate = Arrays.stream(perSecond).sum() * 60 / WINDOW_SECONDS;
        float dial = Math.min(1f, (float) rate / SCALES[scale]);
        int comparator = rate <= 0 ? 0 : Math.max(1, Math.round(dial * 15));
        return new Reading(dial, rate + "/m", comparator, false, false,
            List.of(line("rate", rate), line("rate_scale", SCALES[scale])));
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.putInt("Scale", scale);
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        scale = compound.contains("Scale") ? Math.floorMod(compound.getInt("Scale"), SCALES.length) : 2;
        super.read(compound, registries, clientPacket);
    }
}
