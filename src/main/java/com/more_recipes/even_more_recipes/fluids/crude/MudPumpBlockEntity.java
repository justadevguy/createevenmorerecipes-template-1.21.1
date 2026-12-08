package com.more_recipes.even_more_recipes.fluids.crude;

import java.util.List;

import com.more_recipes.even_more_recipes.fluids.ExpansionFluids;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/** The Mud Pump's 4000 mB Drilling Mud tank (fill only from outside). While it spins it feeds an adjacent Wellhead. */
public class MudPumpBlockEntity extends KineticBlockEntity {

    public static final int CAPACITY = 4000;
    public static final double STRESS_IMPACT = 4;

    private final FluidTank tank = new FluidTank(CAPACITY, stack -> stack.getFluid() == ExpansionFluids.DRILLING_MUD.source().get()) {
        @Override
        protected void onContentsChanged() {
            tankDirty = true;
            setChanged();
        }
    };
    private final IFluidHandler fillOnly = new FillOnly();
    private boolean tankDirty;

    public MudPumpBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public FluidTank tank() {
        return tank;
    }

    public IFluidHandler fluidHandler() {
        return fillOnly;
    }

    /** True while the pump spins and holds mud. */
    public boolean supplying() {
        return getSpeed() != 0 && !tank.isEmpty();
    }

    /** Takes up to {@code amount} mB for the Wellhead. */
    public int takeMud(int amount) {
        return tank.drain(amount, IFluidHandler.FluidAction.EXECUTE).getAmount();
    }

    @Override
    public void tick() {
        super.tick();
        if (level != null && !level.isClientSide && tankDirty && level.getGameTime() % 10 == 0) {
            tankDirty = false;
            sendData();
        }
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        tooltip.add(Component.literal("    ").append(Component.translatable(WellheadBlockEntity.KEY + "mud", tank.getFluidAmount(), CAPACITY)
            .withStyle(ChatFormatting.GOLD)));
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        return true;
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.put("Tank", tank.writeToNBT(registries, new CompoundTag()));
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        tank.readFromNBT(registries, compound.getCompound("Tank"));
        super.read(compound, registries, clientPacket);
    }

    /** Mud goes in; only the pump itself takes it out. */
    private final class FillOnly implements IFluidHandler {
        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public FluidStack getFluidInTank(int index) {
            return tank.getFluid();
        }

        @Override
        public int getTankCapacity(int index) {
            return CAPACITY;
        }

        @Override
        public boolean isFluidValid(int index, FluidStack stack) {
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
