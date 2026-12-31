package com.more_recipes.even_more_recipes.trades.water;

import java.util.List;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * Lifts {@link #MB_PER_RPM_SECOND} mB of water per second per RPM from the water source (or waterlogged block) below into a
 * {@link #CAPACITY} mB tank and pushes the tank into the fluid container above every 4 ticks. The source is not used up. No scans:
 * one fluid-state look every second. The constants are quoted in lang, the JEI page and the guide.
 */
public class ArchimedesScrewBlockEntity extends KineticBlockEntity {

    public static final int CAPACITY = 1000;
    public static final int MB_PER_RPM_SECOND = 5;

    /** Water only; pipes and neighbours can take from it but nothing fills it from outside. */
    private final class ScrewTank extends FluidTank {
        ScrewTank() {
            super(CAPACITY, fluid -> fluid.getFluid() == Fluids.WATER);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return 0;
        }

        int pump(int amount) {
            return super.fill(new FluidStack(Fluids.WATER, amount), FluidAction.EXECUTE);
        }

        @Override
        protected void onContentsChanged() {
            setChanged();
        }
    }

    private final ScrewTank tank = new ScrewTank();
    private float carry;
    private boolean wet;
    private int look;

    public ArchimedesScrewBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public FluidTank tank() {
        return tank;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        if (look-- <= 0) {
            look = 20;
            FluidState below = level.getFluidState(worldPosition.below());
            wet = below.getType() == Fluids.WATER;
        }
        float speed = Math.abs(getSpeed());
        if (wet && speed >= 1.0F && !isOverStressed() && tank.getSpace() > 0) {
            carry += speed * MB_PER_RPM_SECOND / 20.0F;
            int whole = (int) carry;
            if (whole > 0) {
                carry -= whole;
                tank.pump(Math.min(whole, tank.getSpace()));
            }
        }
        if (!tank.isEmpty() && (level.getGameTime() & 3) == 0) {
            IFluidHandler above = level.getCapability(Capabilities.FluidHandler.BLOCK, worldPosition.above(), Direction.DOWN);
            if (above != null) {
                int taken = above.fill(tank.drain(tank.getFluidAmount(), IFluidHandler.FluidAction.SIMULATE), IFluidHandler.FluidAction.EXECUTE);
                if (taken > 0)
                    tank.drain(taken, IFluidHandler.FluidAction.EXECUTE);
            }
        }
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        tooltip.add(Component.literal("    ").append(Component.translatable("fluid_type.minecraft.water"))
            .append(": " + tank.getFluidAmount() + " / " + CAPACITY + " mB").withStyle(ChatFormatting.AQUA));
        return true;
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(compound, registries, clientPacket);
        compound.put("Tank", tank.writeToNBT(registries, new CompoundTag()));
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        if (compound.contains("Tank"))
            tank.readFromNBT(registries, compound.getCompound("Tank"));
    }
}
