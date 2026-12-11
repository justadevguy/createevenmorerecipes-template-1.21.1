package com.more_recipes.even_more_recipes.ironworks.slag;

import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.fluid.CombinedTankWrapper;
import com.simibubi.create.foundation.fluid.SmartFluidTank;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

public class SlagGranulatorBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int TANK_CAPACITY = 4000;
    public static final int SLAG_MB = 250;
    public static final int WATER_MB = 250;
    public static final int PROCESS_TICKS = 40;
    private static final ResourceLocation MOLTEN_SLAG_ID = ResourceLocation.fromNamespaceAndPath("createevenmorerecipes", "molten_slag");

    private final SmartFluidTank slagTank;
    private final SmartFluidTank waterTank;
    private final IFluidHandler fluidHandler;
    private final ItemStackHandler outputInv;
    private int progress;

    public SlagGranulatorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        this.slagTank = new SmartFluidTank(TANK_CAPACITY, this::onFluidChanged) {
            @Override
            public boolean isFluidValid(FluidStack stack) {
                return isMoltenSlag(stack.getFluid());
            }
        };
        this.waterTank = new SmartFluidTank(TANK_CAPACITY, this::onFluidChanged) {
            @Override
            public boolean isFluidValid(FluidStack stack) {
                return stack.getFluid().isSame(Fluids.WATER);
            }
        };
        this.fluidHandler = new CombinedTankWrapper(slagTank, waterTank);
        this.outputInv = new ItemStackHandler(1) {
            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return false;
            }

            @Override
            protected void onContentsChanged(int slot) {
                notifyUpdate();
            }
        };
    }

    private static boolean isMoltenSlag(Fluid fluid) {
        return BuiltInRegistries.FLUID.getKey(fluid).equals(MOLTEN_SLAG_ID);
    }

    private void onFluidChanged(FluidStack stack) {
        notifyUpdate();
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide) {
            return;
        }
        if (slagTank.getFluidAmount() < SLAG_MB || waterTank.getFluidAmount() < WATER_MB) {
            progress = 0;
            return;
        }
        ItemStack out = outputInv.getStackInSlot(0);
        if (!out.isEmpty() && (!out.is(SlagGranulators.SLAG_SAND_ITEM.get()) || out.getCount() >= out.getMaxStackSize())) {
            return;
        }
        progress++;
        if (progress >= PROCESS_TICKS) {
            progress = 0;
            slagTank.drain(SLAG_MB, IFluidHandler.FluidAction.EXECUTE);
            waterTank.drain(WATER_MB, IFluidHandler.FluidAction.EXECUTE);
            if (out.isEmpty()) {
                outputInv.setStackInSlot(0, new ItemStack(SlagGranulators.SLAG_SAND_ITEM.get(), 1));
            } else {
                out.grow(1);
                outputInv.setStackInSlot(0, out);
            }
            notifyUpdate();
        }
    }

    public ItemStack extractOutput() {
        return outputInv.extractItem(0, 64, false);
    }

    public IFluidHandler fluidHandler() {
        return fluidHandler;
    }

    public IItemHandler itemHandler() {
        return outputInv;
    }

    @Override
    public void destroy() {
        super.destroy();
        if (level != null) {
            ItemStack out = outputInv.getStackInSlot(0);
            if (!out.isEmpty()) {
                net.minecraft.world.Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), out);
            }
        }
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("SlagTank", slagTank.writeToNBT(registries, new CompoundTag()));
        tag.put("WaterTank", waterTank.writeToNBT(registries, new CompoundTag()));
        tag.put("Output", outputInv.serializeNBT(registries));
        tag.putInt("Progress", progress);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        slagTank.readFromNBT(registries, tag.getCompound("SlagTank"));
        waterTank.readFromNBT(registries, tag.getCompound("WaterTank"));
        outputInv.deserializeNBT(registries, tag.getCompound("Output"));
        progress = tag.getInt("Progress");
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        containedFluidTooltip(tooltip, isPlayerSneaking, fluidHandler);
        return true;
    }
}
