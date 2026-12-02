package com.more_recipes.even_more_recipes.compressed_drain;

import com.simibubi.create.content.kinetics.belt.transport.TransportedItemStack;

import net.minecraft.core.Direction;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;

/** Create's drain item handler (funnels, hoppers), taking as many items as the Compressed Item Drain accepts. */
public class CompressedItemDrainItemHandler implements IItemHandler {

    private final CompressedItemDrainBlockEntity blockEntity;
    private final Direction side;

    public CompressedItemDrainItemHandler(CompressedItemDrainBlockEntity blockEntity, Direction side) {
        this.blockEntity = blockEntity;
        this.side = side;
    }

    @Override
    public int getSlots() {
        return 1;
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        return blockEntity.getHeldItemStack();
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        if (stack.isEmpty() || !blockEntity.getHeldItemStack().isEmpty())
            return stack;

        int accepted = Math.min(blockEntity.acceptedCount(stack), stack.getMaxStackSize());
        ItemStack returned = accepted < stack.getCount() ? stack.copyWithCount(stack.getCount() - accepted) : ItemStack.EMPTY;
        if (!simulate) {
            TransportedItemStack heldItem = new TransportedItemStack(stack.copyWithCount(accepted));
            heldItem.prevBeltPosition = 0;
            blockEntity.setHeldItem(heldItem, side.getOpposite());
            blockEntity.notifyUpdate();
        }
        return returned;
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        TransportedItemStack held = blockEntity.heldItem();
        if (held == null)
            return ItemStack.EMPTY;

        ItemStack stack = held.stack.copy();
        ItemStack extracted = stack.split(amount);
        if (!simulate) {
            held.stack = stack;
            if (stack.isEmpty())
                blockEntity.clearHeldItem();
            blockEntity.notifyUpdate();
        }
        return extracted;
    }

    @Override
    public int getSlotLimit(int slot) {
        return Item.ABSOLUTE_MAX_STACK_SIZE;
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        return true;
    }
}
