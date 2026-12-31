package com.more_recipes.even_more_recipes.trolley;

import com.simibubi.create.content.logistics.vault.ItemVaultBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * A Vault Dock: a Loading Station against an Item Vault (Create's or one of ours; nothing else). It moves many stacks per
 * round, going through the vault once instead of once per stack.
 */
public class VaultDockBlockEntity extends LoadingStationBlockEntity {

    public VaultDockBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    private boolean compressed() {
        return ((VaultDockBlock) getBlockState().getBlock()).compressed();
    }

    @Override
    protected int interval() {
        return compressed() ? Trolleys.COMPRESSED_DOCK_INTERVAL : Trolleys.DOCK_INTERVAL;
    }

    @Override
    protected int stacksPerRound() {
        return compressed() ? Trolleys.COMPRESSED_DOCK_STACKS : Trolleys.DOCK_STACKS;
    }

    @Override
    protected IItemHandler inventory() {
        BlockPos vault = worldPosition.relative(getBlockState().getValue(LoadingStationBlock.FACING));
        return level.getBlockState(vault).getBlock() instanceof ItemVaultBlock ? super.inventory() : null;
    }

    @Override
    protected int loadStacks(IItemHandler inventory) {
        NonNullList<ItemStack> cargo = TrolleyItem.cargo(held);
        int stacks = 0;
        for (int slot = 0; slot < inventory.getSlots() && stacks < stacksPerRound(); slot++) {
            ItemStack probe = inventory.extractItem(slot, 64, true);
            if (probe.isEmpty() || !TrolleyItem.mayCarry(level, held, probe))
                continue;
            int fits = probe.getCount() - TrolleyItem.merge(copy(cargo), probe).getCount();
            if (fits <= 0)
                continue;
            ItemStack taken = inventory.extractItem(slot, fits, false);
            ItemStack rest = TrolleyItem.merge(cargo, taken);
            if (!rest.isEmpty())
                ItemHandlerHelper.insertItem(inventory, rest, false);
            stacks++;
        }
        if (stacks > 0)
            TrolleyItem.setCargo(held, cargo);
        return stacks;
    }

    private static NonNullList<ItemStack> copy(NonNullList<ItemStack> cargo) {
        NonNullList<ItemStack> copy = NonNullList.withSize(cargo.size(), ItemStack.EMPTY);
        for (int i = 0; i < cargo.size(); i++)
            copy.set(i, cargo.get(i).copy());
        return copy;
    }

    @Override
    protected int unloadStacks(IItemHandler inventory) {
        NonNullList<ItemStack> cargo = TrolleyItem.cargo(held);
        int stacks = 0;
        for (int i = 0; i < cargo.size() && stacks < stacksPerRound(); i++) {
            ItemStack stack = cargo.get(i);
            if (stack.isEmpty() || !unloadAllowed(held, stack))
                continue;
            ItemStack left = ItemHandlerHelper.insertItem(inventory, stack, false);
            if (left.getCount() == stack.getCount())
                continue;
            unloaded(held, stack.copyWithCount(stack.getCount() - left.getCount()));
            cargo.set(i, left);
            stacks++;
        }
        if (stacks > 0)
            TrolleyItem.setCargo(held, cargo);
        return stacks;
    }
}
