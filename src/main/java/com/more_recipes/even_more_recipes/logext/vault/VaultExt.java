package com.more_recipes.even_more_recipes.logext.vault;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.mixin.ItemVaultBlockEntityAccessor;
import com.simibubi.create.content.logistics.vault.ItemVaultBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.inventory.VersionedInventoryWrapper;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * The Logistics Extensions on one vault multiblock, kept on its controller block entity ({@link VaultExtHolder}).
 * Extensions register themselves when they attach ({@link VaultExtBlockEntity}); {@link LogExtVaultInv} asks this state on
 * every insert and extract, so there is nothing to invalidate when an extension comes or goes (only the version of the
 * inventory, so a Packager that waits for a change looks again).
 */
public final class VaultExt {

    private final ItemVaultBlockEntity controller;
    private final List<VaultExtPart> extensions = new ArrayList<>(2);

    public VaultExt(ItemVaultBlockEntity controller) {
        this.controller = controller;
    }

    /** The state of a vault multiblock; {@code controller} must be its controller block entity. */
    public static VaultExt of(ItemVaultBlockEntity controller) {
        return ((VaultExtHolder) controller).logext$vaultExt();
    }

    public boolean isEmpty() {
        return extensions.isEmpty();
    }

    public List<VaultExtPart> extensions() {
        return extensions;
    }

    public void add(VaultExtPart extension) {
        if (!extensions.contains(extension))
            extensions.add(extension);
        changed();
    }

    public void remove(VaultExtPart extension) {
        extensions.remove(extension);
        changed();
    }

    /** Best offer wins: the largest stack multiplier of the attached Vault Stacks (1 without one). */
    public int stackMultiplier() {
        int best = 1;
        for (VaultExtPart extension : extensions)
            if (!extension.isRemoved())
                best = Math.max(best, extension.stackMultiplier());
        return best;
    }

    /** Filters accept as a union; no filter at all (or an empty one) accepts everything. */
    public boolean accepts(ItemStack stack) {
        boolean filtered = false;
        for (VaultExtPart extension : extensions) {
            if (extension.isRemoved() || !extension.isFilter())
                continue;
            filtered = true;
            if (extension.filterAccepts(stack))
                return true;
        }
        return !filtered;
    }

    /** Whether a powered Vault Lock keeps items from coming out. */
    public boolean locked() {
        for (VaultExtPart extension : extensions)
            if (!extension.isRemoved() && extension.locks())
                return true;
        return false;
    }

    /** Whether a Vault Overflow or Vault Void is attached (the insert then checks if the vault is full for the item). */
    public boolean hasOverflow() {
        for (VaultExtPart extension : extensions)
            if (!extension.isRemoved() && extension.overflowOrder() > 0)
                return true;
        return false;
    }

    /** Runs the overflow extensions in order (Overflow before Void) on an item the vault has no room for. */
    public ItemStack overflow(ItemStack rest, boolean simulate) {
        for (int order = 1; order <= 2 && !rest.isEmpty(); order++)
            for (VaultExtPart extension : List.copyOf(extensions))
                if (!extension.isRemoved() && extension.overflowOrder() == order)
                    rest = extension.overflow(rest, simulate);
        return rest;
    }

    /** Largest stack of {@code stack} the vault takes in one slot, including the Vault Stack boost. */
    public int slotLimitFor(ItemStack stack) {
        int max = stack.getMaxStackSize();
        return max <= 1 ? max : max * stackMultiplier();
    }

    /** The extension changed what the vault does: let inventory watchers (Packagers) look again. */
    public void changed() {
        IItemHandler handler = ((ItemVaultBlockEntityAccessor) controller).createevenmorerecipes$itemCapability() == null
            ? null : ((ItemVaultBlockEntityAccessor) controller).createevenmorerecipes$itemCapability().getCapability();
        if (handler instanceof VersionedInventoryWrapper versioned)
            versioned.incrementVersion();
    }
}
