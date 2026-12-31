package com.more_recipes.even_more_recipes.logext.vault;

import java.util.List;

import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A vault extension that has its own ghost filter slot on the plate to choose an item (Vault Label, Void, Ejector). Unlike
 * the {@link VaultFilterBlockEntity} this one does not limit what the vault takes in.
 */
public abstract class VaultFilteredExtBlockEntity extends VaultExtBlockEntity {

    protected FilteringBehaviour filtering;

    protected VaultFilteredExtBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        filtering = new FilteringBehaviour(this, new VaultFilterBlockEntity.PlateSlot());
        filtering.withCallback(filter -> onFilterChanged());
        behaviours.add(filtering);
    }

    /** The chosen item or filter (empty = none chosen). */
    public ItemStack chosen() {
        return filtering == null ? ItemStack.EMPTY : filtering.getFilter();
    }

    public boolean hasChoice() {
        return !chosen().isEmpty();
    }

    /** Whether {@code stack} passes the chosen filter; false when nothing is chosen. */
    public boolean chosenMatches(ItemStack stack) {
        return filtering != null && hasChoice() && filtering.test(stack);
    }

    protected void onFilterChanged() {}
}
