package com.more_recipes.even_more_recipes.logext.vault;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.logext.LogExtBlockEntity;
import com.more_recipes.even_more_recipes.logext.LogExtKind;
import com.simibubi.create.content.logistics.vault.ItemVaultBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A Logistics Extension on a vault. It registers with the {@link VaultExt} of the multiblock's controller, so every
 * block of the multiblock shares it. Subclasses override the hooks they use.
 */
public abstract class VaultExtBlockEntity extends LogExtBlockEntity implements VaultExtPart {

    protected VaultExtBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, LogExtKind.VAULT);
    }

    @Override
    protected @Nullable BlockEntity resolve(@Nullable BlockEntity host) {
        return host instanceof ItemVaultBlockEntity vault ? vault.getControllerBE() : null;
    }

    /** The controller of the vault this sits on (null when it is not attached). */
    public @Nullable ItemVaultBlockEntity vault() {
        return isAttached() && target() instanceof ItemVaultBlockEntity vault ? vault : null;
    }

    @Override
    protected void attach(BlockEntity newTarget) {
        if (newTarget instanceof ItemVaultBlockEntity vault)
            VaultExt.of(vault).add(this);
    }

    @Override
    protected void detach(BlockEntity oldTarget) {
        if (oldTarget instanceof ItemVaultBlockEntity vault)
            VaultExt.of(vault).remove(this);
    }

    @Override
    public void onStateChanged() {
        ItemVaultBlockEntity vault = vault();
        if (vault != null)
            VaultExt.of(vault).changed();
    }

    /** Slot size multiplier this extension offers (1 = none). */
    public int stackMultiplier() {
        return 1;
    }

    public boolean isFilter() {
        return false;
    }

    public boolean filterAccepts(ItemStack stack) {
        return true;
    }

    /** Whether this extension currently keeps items from being taken out. */
    public boolean locks() {
        return false;
    }

    /**
     * 0 = this extension does nothing about a full vault; 1 and 2 run, in that order, when an insert finds no room for the
     * stack (Vault Overflow passes it on, then Vault Void may destroy it).
     */
    public int overflowOrder() {
        return 0;
    }

    /** What is left of {@code rest} (an item the vault has no room for) after this extension dealt with it. */
    public ItemStack overflow(ItemStack rest, boolean simulate) {
        return rest;
    }
}
