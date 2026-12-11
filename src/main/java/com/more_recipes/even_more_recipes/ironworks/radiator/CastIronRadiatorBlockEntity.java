package com.more_recipes.even_more_recipes.ironworks.radiator;

import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.fluid.SmartFluidTank;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

public class CastIronRadiatorBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int TANK_CAPACITY = 2000;
    public static final int CONSUME_MB_PER_LAZY = 1;
    public static final int LAZY_TICK_RATE = 20;

    private final SmartFluidTank tank;

    public CastIronRadiatorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        setLazyTickRate(LAZY_TICK_RATE);
        this.tank = new SmartFluidTank(TANK_CAPACITY, this::onFluidChanged) {
            @Override
            public boolean isFluidValid(FluidStack stack) {
                return isHotFluid(stack);
            }
        };
    }

    private static boolean isHotFluid(FluidStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        if (stack.getFluid().getFluidType().getTemperature(stack) >= 400) {
            return true;
        }
        String path = BuiltInRegistries.FLUID.getKey(stack.getFluid()).getPath();
        return path.contains("hot_oil") || path.contains("steam") || path.contains("molten");
    }

    private void onFluidChanged(FluidStack stack) {
        notifyUpdate();
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    @Override
    public void lazyTick() {
        super.lazyTick();
        if (level == null || level.isClientSide) {
            return;
        }
        boolean hot = !tank.isEmpty();
        if (hot) {
            tank.drain(CONSUME_MB_PER_LAZY, IFluidHandler.FluidAction.EXECUTE);
        }
        BlockState state = getBlockState();
        if (state.getValue(CastIronRadiatorBlock.LIT) != hot) {
            level.setBlock(worldPosition, state.setValue(CastIronRadiatorBlock.LIT, hot), 3);
        }
    }

    public IFluidHandler fluidHandler() {
        return tank;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Tank", tank.writeToNBT(registries, new CompoundTag()));
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        tank.readFromNBT(registries, tag.getCompound("Tank"));
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        containedFluidTooltip(tooltip, isPlayerSneaking, tank);
        return true;
    }
}
