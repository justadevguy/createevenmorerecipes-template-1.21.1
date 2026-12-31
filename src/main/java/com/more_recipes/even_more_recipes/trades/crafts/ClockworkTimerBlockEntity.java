package com.more_recipes.even_more_recipes.trades.crafts;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Counts server ticks while the shaft turns and pulses {@link ClockworkTimerBlock#POWERED} for {@link #PULSE} ticks every
 * {@link #period(float)} ticks. No scans: one counter per timer. The constants are quoted in lang, the JEI page and the guide.
 */
public class ClockworkTimerBlockEntity extends KineticBlockEntity {

    /** Ticks between pulses at 1 RPM; the period is this divided by the speed. */
    public static final int BASE_PERIOD = 1280;
    public static final int MIN_PERIOD = 4;
    public static final int PULSE = 2;

    private int counter;
    private int pulse;
    private int lastProgress;

    public ClockworkTimerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public static int period(float speed) {
        return Math.max(MIN_PERIOD, Math.round(BASE_PERIOD / Math.max(1.0F, Math.abs(speed))));
    }

    /** 0 to 15: how far the next pulse is (the comparator output). */
    public int progress() {
        float speed = Math.abs(getSpeed());
        return speed < 1.0F ? 0 : Math.min(15, counter * 16 / period(speed));
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        BlockState state = getBlockState();
        // the pulse is part of the period: the counter keeps running under it
        if (pulse > 0 && --pulse == 0 && state.getValue(ClockworkTimerBlock.POWERED)) {
            state = state.setValue(ClockworkTimerBlock.POWERED, false);
            level.setBlock(worldPosition, state, 3);
        }
        float speed = Math.abs(getSpeed());
        if (speed < 1.0F || isOverStressed())
            return;
        if (++counter >= period(speed)) {
            counter = 0;
            pulse = PULSE;
            level.setBlock(worldPosition, state.setValue(ClockworkTimerBlock.POWERED, true), 3);
        }
        int progress = progress();
        if (progress != lastProgress) {
            lastProgress = progress;
            level.updateNeighbourForOutputSignal(worldPosition, state.getBlock());
        }
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(compound, registries, clientPacket);
        compound.putInt("Counter", counter);
        compound.putInt("Pulse", pulse);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        counter = compound.getInt("Counter");
        pulse = compound.getInt("Pulse");
    }
}
