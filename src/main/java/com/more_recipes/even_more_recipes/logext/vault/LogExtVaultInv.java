package com.more_recipes.even_more_recipes.logext.vault;

import com.simibubi.create.content.logistics.vault.ItemVaultBlockEntity;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandlerModifiable;

/**
 * What the vault multiblock shows the world when it has extensions: the combined inventory of its blocks, with the
 * Vault Filter (what goes in), the Vault Stack (slots hold more) and the Vault Lock (nothing comes out) applied. Create's
 * own wrapper sits around it (the version counter), the blocks' real handlers under it, so only the capability is
 * changed: wrenching, dropping contents and merging vaults see the plain handlers. It asks {@link VaultExt} on every call and
 * costs one empty-list test when the vault has no extension.
 */
public final class LogExtVaultInv implements IItemHandlerModifiable {

    private final ItemVaultBlockEntity controller;
    private final IItemHandlerModifiable inner;
    /** "No room for this item" is remembered for the rest of the tick (and until something is put in or taken out). */
    private long roomTime = -1;
    private int changes;
    private int roomChanges;
    private ItemStack roomStack = ItemStack.EMPTY;
    private boolean roomFull;

    public LogExtVaultInv(ItemVaultBlockEntity controller, IItemHandlerModifiable inner) {
        this.controller = controller;
        this.inner = inner;
    }

    private VaultExt ext() {
        return VaultExt.of(controller);
    }

    @Override
    public int getSlots() {
        return inner.getSlots();
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        return inner.getStackInSlot(slot);
    }

    @Override
    public void setStackInSlot(int slot, ItemStack stack) {
        changes++;
        inner.setStackInSlot(slot, stack);
    }

    @Override
    public int getSlotLimit(int slot) {
        VaultExt ext = ext();
        return ext.isEmpty() ? inner.getSlotLimit(slot) : inner.getSlotLimit(slot) * ext.stackMultiplier();
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        VaultExt ext = ext();
        return (ext.isEmpty() || ext.accepts(stack)) && inner.isItemValid(slot, stack);
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        VaultExt ext = ext();
        if (ext.isEmpty() || stack.isEmpty())
            return inner.insertItem(slot, stack, simulate);
        if (!simulate)
            changes++;
        ItemStack rest = insertPlain(ext, slot, stack, simulate);
        // Vault Overflow / Void: what the whole vault has no room for goes on to them (never a filtered-out item)
        if (!rest.isEmpty() && ext.hasOverflow() && ext.accepts(stack) && noRoomFor(ext, rest))
            return ext.overflow(rest, simulate);
        return rest;
    }

    /** True when no slot is empty and none holds {@code stack}'s kind below its limit. */
    private boolean noRoomFor(VaultExt ext, ItemStack stack) {
        long now = controller.getLevel() == null ? -1 : controller.getLevel().getGameTime();
        if (now >= 0 && now == roomTime && changes == roomChanges && ItemStack.isSameItemSameComponents(stack, roomStack))
            return roomFull;
        int limit = ext.slotLimitFor(stack);
        boolean full = true;
        for (int slot = 0, slots = inner.getSlots(); slot < slots; slot++) {
            ItemStack existing = inner.getStackInSlot(slot);
            if (existing.isEmpty() || ItemStack.isSameItemSameComponents(stack, existing) && existing.getCount() < limit) {
                full = false;
                break;
            }
        }
        roomTime = now;
        roomChanges = changes;
        roomStack = stack.copyWithCount(1);
        roomFull = full;
        return full;
    }

    private ItemStack insertPlain(VaultExt ext, int slot, ItemStack stack, boolean simulate) {
        if (!ext.accepts(stack))
            return stack;
        int mult = ext.stackMultiplier();
        if (mult <= 1 || stack.getMaxStackSize() <= 1 || slot < 0 || slot >= inner.getSlots())
            return inner.insertItem(slot, stack, simulate);
        ItemStack existing = inner.getStackInSlot(slot);
        int limit = stack.getMaxStackSize() * mult;
        if (!existing.isEmpty()) {
            if (!ItemStack.isSameItemSameComponents(stack, existing))
                return stack;
            limit -= existing.getCount(); // an overfull stack (the extension was removed) just takes nothing more
        }
        if (limit <= 0)
            return stack;
        int moved = Math.min(stack.getCount(), limit);
        if (!simulate)
            inner.setStackInSlot(slot, stack.copyWithCount(existing.getCount() + moved));
        return moved >= stack.getCount() ? ItemStack.EMPTY : stack.copyWithCount(stack.getCount() - moved);
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        VaultExt ext = ext();
        if (!ext.isEmpty() && ext.locked())
            return ItemStack.EMPTY;
        if (!simulate)
            changes++;
        return inner.extractItem(slot, amount, simulate);
    }
}
