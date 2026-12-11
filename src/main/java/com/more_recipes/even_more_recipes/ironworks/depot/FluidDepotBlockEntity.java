package com.more_recipes.even_more_recipes.ironworks.depot;

import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.fluid.SmartFluidTank;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidActionResult;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

public class FluidDepotBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int TANK_CAPACITY = 8000;
    public static final int FILL_RATE_MB = 250;

    private final SmartFluidTank tank;
    private final ItemStackHandler inv;

    public FluidDepotBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        this.tank = new SmartFluidTank(TANK_CAPACITY, this::onFluidChanged);
        this.inv = new ItemStackHandler(1) {
            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return stack.getCapability(Capabilities.FluidHandler.ITEM) != null;
            }

            @Override
            protected void onContentsChanged(int slot) {
                notifyUpdate();
            }
        };
    }

    private void onFluidChanged(FluidStack stack) {
        notifyUpdate();
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || tank.isEmpty()) {
            return;
        }
        ItemStack stack = inv.getStackInSlot(0);
        if (stack.isEmpty()) {
            return;
        }
        FluidActionResult res = FluidUtil.tryFillContainer(stack, tank, FILL_RATE_MB, null, true);
        if (res.isSuccess()) {
            inv.setStackInSlot(0, res.getResult());
            notifyUpdate();
        }
    }

    public ItemStack extractItem() {
        return inv.extractItem(0, 64, false);
    }

    public IFluidHandler fluidHandler() {
        return tank;
    }

    public IItemHandler itemHandler() {
        return inv;
    }

    @Override
    public void destroy() {
        super.destroy();
        if (level != null) {
            ItemStack s = inv.getStackInSlot(0);
            if (!s.isEmpty()) {
                Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), s);
            }
        }
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Tank", tank.writeToNBT(registries, new CompoundTag()));
        tag.put("Inv", inv.serializeNBT(registries));
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        tank.readFromNBT(registries, tag.getCompound("Tank"));
        inv.deserializeNBT(registries, tag.getCompound("Inv"));
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        containedFluidTooltip(tooltip, isPlayerSneaking, tank);
        return true;
    }
}
