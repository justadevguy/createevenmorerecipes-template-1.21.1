package com.more_recipes.even_more_recipes.oilworks.fuel;

import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * The Fuel Pump's {@value #CAPACITY} mB tank, which takes only fuels of the {@code jerrycan_fuels} tag. The capability
 * pipes and machines see is fill-only; the player's hand ({@link #hand()}) can also take fuel out into a Jerrycan,
 * bucket or canister. The fluid is saved on the block entity (a broken pump drops its fuel).
 */
public class FuelPumpBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int CAPACITY = 4000;
    private static final int SYNC_INTERVAL = 5;

    private final FluidTank tank = new FluidTank(CAPACITY, JerrycanItem::canCarry) {
        @Override
        protected void onContentsChanged() {
            onFluidChanged();
        }
    };
    private final IFluidHandler fillOnly = new FillOnly();
    private int lastSignal;
    private boolean syncDirty;

    public FuelPumpBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public FluidTank tank() {
        return tank;
    }

    /** What pipes and machines see: fills fuels, never drains. */
    public IFluidHandler pipeHandler() {
        return fillOnly;
    }

    /** What a player's click uses: the tank itself (fuels in, anything out). */
    public IFluidHandler hand() {
        return tank;
    }

    public FluidStack fluid() {
        return tank.getFluid();
    }

    /** Comparator output: fill level, 0 to 15. */
    public int signal() {
        return tank.isEmpty() ? 0 : Mth.clamp(Mth.lerpDiscrete(tank.getFluidAmount() / (float) CAPACITY, 0, 15), 1, 15);
    }

    private void onFluidChanged() {
        setChanged();
        if (level == null || level.isClientSide)
            return;
        syncDirty = true;
        int signal = signal();
        if (signal != lastSignal) {
            lastSignal = signal;
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (syncDirty && level != null && !level.isClientSide && level.getGameTime() % SYNC_INTERVAL == 0) {
            syncDirty = false;
            sendData();
        }
    }

    @Override
    public void invalidate() {
        super.invalidate();
        invalidateCapabilities();
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(compound, registries, clientPacket);
        compound.put("Tank", tank.writeToNBT(registries, new CompoundTag()));
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        tank.readFromNBT(registries, compound.getCompound("Tank"));
        lastSignal = signal();
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        containedFluidTooltip(tooltip, isPlayerSneaking, fillOnly);
        return true;
    }

    /** Pipes and machines: fuels in, nothing out. */
    private class FillOnly implements IFluidHandler {
        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public FluidStack getFluidInTank(int t) {
            return tank.getFluid();
        }

        @Override
        public int getTankCapacity(int t) {
            return tank.getCapacity();
        }

        @Override
        public boolean isFluidValid(int t, FluidStack stack) {
            return tank.isFluidValid(stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return tank.fill(resource, action);
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return FluidStack.EMPTY;
        }
    }
}
