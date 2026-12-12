package com.more_recipes.even_more_recipes.industry2.world.trap;

import java.util.List;

import com.more_recipes.even_more_recipes.fluids.cold.ColdDemander;
import com.more_recipes.even_more_recipes.fluids.cold.ColdLevel;
import com.more_recipes.even_more_recipes.fluids.cold.ColdPlateBlock;
import com.more_recipes.even_more_recipes.industry.IndustryFluids;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * The Cryogenic Trap's tank: 4000 mB of Coolant only (fill-only from pipes). While it holds any Coolant its block state
 * is {@link ColdLevel#CRYOGENIC}; 1 mB drains every 20 ticks, only while a neighbouring {@link ColdDemander} demands
 * cold (so it costs nothing while the column is idle).
 */
public class CryogenicTrapBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int CAPACITY = 4000;
    /** mB drained per interval while a neighbour demands cold. */
    public static final int DRAIN = 1;
    /** Ticks per drain. */
    public static final int INTERVAL = 20;

    public final FluidTank tank = new FluidTank(CAPACITY, stack -> stack.getFluid().isSame(IndustryFluids.COOLANT.source().get())) {
        @Override
        protected void onContentsChanged() {
            changed = true;
            setChanged();
        }
    };
    private final IFluidHandler handler = new FillOnly();

    private boolean changed = true;
    private int timer;
    private boolean draining;

    public CryogenicTrapBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public IFluidHandler fluidHandler() {
        return handler;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        if (changed) {
            changed = false;
            setCold(tank.getFluidAmount() > 0 ? ColdLevel.CRYOGENIC : ColdLevel.NONE);
            notifyUpdate();
        }
        if (++timer >= INTERVAL) {
            timer = 0;
            boolean now = tank.getFluidAmount() > 0 && demanded();
            if (now)
                tank.drain(DRAIN, IFluidHandler.FluidAction.EXECUTE);
            if (now != draining) {
                draining = now;
                notifyUpdate();
            }
        }
    }

    private boolean demanded() {
        for (Direction side : Direction.values())
            if (level.getBlockEntity(worldPosition.relative(side)) instanceof ColdDemander demander
                && demander.coldDemand() != ColdLevel.NONE)
                return true;
        return false;
    }

    private void setCold(ColdLevel cold) {
        BlockState state = getBlockState();
        if (!state.hasProperty(ColdPlateBlock.COLD) || state.getValue(ColdPlateBlock.COLD) == cold)
            return;
        level.setBlock(worldPosition, state.setValue(ColdPlateBlock.COLD, cold), 3);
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
        compound.putInt("Timer", timer);
        compound.putBoolean("Draining", draining);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        tank.readFromNBT(registries, compound.getCompound("Tank"));
        timer = compound.getInt("Timer");
        draining = compound.getBoolean("Draining");
        changed = true;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(Component.translatable("block.createevenmorerecipes.cryogenic_trap")));
        Component contents = tank.isEmpty()
            ? Component.translatable("createevenmorerecipes.cold_plate.empty").withStyle(ChatFormatting.DARK_GRAY)
            : Component.empty().append(tank.getFluid().getHoverName())
                .append(" " + tank.getFluidAmount() + " / " + CAPACITY + " mB").withStyle(ChatFormatting.AQUA);
        CreateLang.builder().add(Component.translatable("createevenmorerecipes.cryogenic_trap.tank", contents)
            .withStyle(ChatFormatting.GRAY)).forGoggles(tooltip, 1);
        CreateLang.builder().add(Component.translatable("createevenmorerecipes.cryogenic_trap."
            + (draining ? "draining" : "idle")).withStyle(draining ? ChatFormatting.GREEN : ChatFormatting.GRAY))
            .forGoggles(tooltip, 1);
        return true;
    }

    /** Fill-only, Coolant only. */
    private class FillOnly implements IFluidHandler {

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
