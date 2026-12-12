package com.more_recipes.even_more_recipes.transport.vault;

import com.more_recipes.even_more_recipes.transport.TransportTier;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;

public class LockedVaultBlockEntity extends TierVaultBlockEntity {

    public LockedVaultBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, TransportTier.STEEL);
    }

    /** The block asked about decides: a powered block of the vault gives nothing out. */
    @Override
    protected IItemHandler exposed() {
        IItemHandler inner = super.exposed();
        if (inner == null || !getBlockState().hasProperty(LockedVaultBlock.LOCKED) || !getBlockState().getValue(LockedVaultBlock.LOCKED))
            return inner;
        return new IItemHandler() {
            @Override public int getSlots() { return inner.getSlots(); }
            @Override public ItemStack getStackInSlot(int slot) { return inner.getStackInSlot(slot); }
            @Override public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) { return inner.insertItem(slot, stack, simulate); }
            @Override public ItemStack extractItem(int slot, int amount, boolean simulate) { return ItemStack.EMPTY; }
            @Override public int getSlotLimit(int slot) { return inner.getSlotLimit(slot); }
            @Override public boolean isItemValid(int slot, ItemStack stack) { return inner.isItemValid(slot, stack); }
        };
    }
}
