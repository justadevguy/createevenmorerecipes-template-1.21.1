package com.more_recipes.even_more_recipes.trades.water;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * Drains {@link #RATES}[rate] mB of water per tick and pulses {@link WaterClockBlock#POWERED} for {@link #PULSE_TICKS} ticks every
 * {@link #PULSE_VOLUME} mB drained. One counter, no scans; it does nothing while the tank is empty. The constants are quoted in
 * lang, the JEI page and the guide.
 */
public class WaterClockBlockEntity extends BlockEntity {

    public static final int CAPACITY = 1000;
    public static final int PULSE_VOLUME = 250;
    public static final int PULSE_TICKS = 2;
    /** mB drained per tick for the three settings (Slow, Medium, Fast). */
    public static final int[] RATES = {1, 2, 4};

    /** Water in only; nothing takes it out but the clock itself. */
    private final class ClockTank extends FluidTank {
        ClockTank() {
            super(CAPACITY, fluid -> fluid.getFluid() == Fluids.WATER);
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return FluidStack.EMPTY;
        }

        int use(int amount) {
            return super.drain(amount, FluidAction.EXECUTE).getAmount();
        }

        @Override
        protected void onContentsChanged() {
            setChanged();
        }
    }

    private final ClockTank tank = new ClockTank();
    private int rate;
    private int drained;
    private int pulse;
    private int lastLevel;

    public WaterClockBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public FluidTank tank() {
        return tank;
    }

    /** 0 to 15: the water level (the comparator output; any water at all reads at least 1). */
    public int waterLevel() {
        int amount = tank.getFluidAmount();
        return amount <= 0 ? 0 : Math.max(1, amount * 15 / CAPACITY);
    }

    /** Switches to the next rate and returns its number (1 to 3). */
    public int cycleRate() {
        rate = (rate + 1) % RATES.length;
        setChanged();
        return rate + 1;
    }

    /** Seconds between two pulses at the current rate. */
    public double pulseSeconds() {
        return PULSE_VOLUME / (double) RATES[rate] / 20.0;
    }

    public void tick() {
        if (level == null)
            return;
        BlockState state = getBlockState();
        if (pulse > 0 && --pulse == 0 && state.getValue(WaterClockBlock.POWERED))
            level.setBlock(worldPosition, state.setValue(WaterClockBlock.POWERED, false), 3);
        if (!tank.isEmpty()) {
            drained += tank.use(Math.min(RATES[rate], tank.getFluidAmount()));
            if (drained >= PULSE_VOLUME) {
                drained -= PULSE_VOLUME;
                pulse = PULSE_TICKS;
                level.setBlock(worldPosition, state.setValue(WaterClockBlock.POWERED, true), 3);
            }
        }
        int now = waterLevel();
        if (now != lastLevel) {
            lastLevel = now;
            level.updateNeighbourForOutputSignal(worldPosition, state.getBlock());
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Tank", tank.writeToNBT(registries, new CompoundTag()));
        tag.putInt("Rate", rate);
        tag.putInt("Drained", drained);
        tag.putInt("Pulse", pulse);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Tank"))
            tank.readFromNBT(registries, tag.getCompound("Tank"));
        rate = Math.floorMod(tag.getInt("Rate"), RATES.length);
        drained = tag.getInt("Drained");
        pulse = tag.getInt("Pulse");
        lastLevel = waterLevel();
    }
}
