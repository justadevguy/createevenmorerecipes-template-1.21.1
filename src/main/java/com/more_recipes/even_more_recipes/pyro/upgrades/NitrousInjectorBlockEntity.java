package com.more_recipes.even_more_recipes.pyro.upgrades;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.util.OneTankFluidHandler;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/** One tank of Oxygen or Liquid Oxygen (liquid lasts twice as long). */
public class NitrousInjectorBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int CAPACITY = 4000;

    private final FluidTank tank = new FluidTank(CAPACITY, stack -> isFuel(stack)) {
        @Override
        protected void onContentsChanged() {
            dirty = true;
            setChanged();
        }
    };
    private final IFluidHandler handler = OneTankFluidHandler.fillOnly(tank);
    private boolean dirty;
    /** Liquid Oxygen: every second drain is free. */
    private boolean freeDrain;

    public NitrousInjectorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    private static boolean isOxygen(FluidStack stack, String name) {
        ResourceLocation id = BuiltInRegistries.FLUID.getKey(stack.getFluid());
        return id.getNamespace().equals(CreateEvenMoreRecipes.MODID) && id.getPath().equals(name);
    }

    public static boolean isFuel(FluidStack stack) {
        return isOxygen(stack, "oxygen") || isOxygen(stack, "liquid_oxygen");
    }

    public IFluidHandler fluidHandler() { return handler; }

    /** Asked by a running engine every 10 ticks: true (and oxygen spent) while powered and filled. */
    public boolean boost() {
        if (level == null || tank.isEmpty() || !level.hasNeighborSignal(worldPosition))
            return false;
        if (isOxygen(tank.getFluid(), "liquid_oxygen")) {
            freeDrain = !freeDrain;
            if (!freeDrain)
                return true;
        }
        tank.drain(PyroUpgrades.NITRO_MB, IFluidHandler.FluidAction.EXECUTE);
        return true;
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    @Override
    public void tick() {
        super.tick();
        if (dirty && level != null && !level.isClientSide && level.getGameTime() % 10 == 0) {
            dirty = false;
            sendData();
        }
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
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        return containedFluidTooltip(tooltip, isPlayerSneaking, handler);
    }
}
