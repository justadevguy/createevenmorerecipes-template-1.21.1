package com.more_recipes.even_more_recipes.supply.contracts;

import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import java.util.List;

import com.more_recipes.even_more_recipes.trolley.LoadingStationBlockEntity;
import com.more_recipes.even_more_recipes.trolley.TankerTrolleyItem;
import com.more_recipes.even_more_recipes.trolley.Trolleys;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.items.IItemHandler;

/** A rail stop with its own contract clipboard: item trolleys and tankers unload into it and leave. */
public class TrolleyDockBlockEntity extends LoadingStationBlockEntity {
    private final ContractBay bay = new ContractBay(this, 1, false);

    public TrolleyDockBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public ContractBay bay() {
        return bay;
    }

    @Override
    protected IItemHandler inventory() {
        return bay.items;
    }

    @Override
    protected int acceptedCount(ItemStack stack) {
        if (!TankerTrolleyItem.is(stack))
            return super.acceptedCount(stack);
        FluidStack fluid = TankerTrolleyItem.fluid(stack);
        return !holdsTrolley() && !isReserved() && routeCheck(stack) >= 0 && !fluid.isEmpty()
            && bay.fluids.fill(fluid.copyWithAmount(1), FluidAction.SIMULATE) > 0 ? 1 : 0;
    }

    /** Unloads what the contract still wants, then sends the trolley on, full or not. */
    @Override
    protected void work() {
        int moved = 0;
        if (TankerTrolleyItem.is(held)) {
            FluidStack fluid = TankerTrolleyItem.drain(held, Trolleys.FLUID_DOCK_PER_ROUND, true);
            if (!fluid.isEmpty()) {
                moved = bay.fluids.fill(fluid, FluidAction.EXECUTE);
                if (moved > 0)
                    TankerTrolleyItem.drain(held, moved, false);
            }
        } else
            moved = unloadStacks(bay.items);
        if (moved > 0)
            notifyChange();
        else
            dispatch();
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        bay.lines().forEach(line -> tooltip.add(Component.literal("    ").append(line)));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        bay.write(tag, registries);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        bay.read(tag, registries);
    }
}
