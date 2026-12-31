package com.more_recipes.even_more_recipes.logext.vault;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * Vault Overflow: what the vault has no room for is passed on to the inventory in front of the plate (a second vault, a
 * chest, a barrel, a belt funnel...). Only items that were really turned away are forwarded; nothing inside is moved. A
 * guard stops two Overflows that face each other (or a ring of vaults) from passing an item back and forth forever.
 */
public class VaultOverflowBlockEntity extends VaultExtBlockEntity {

    private boolean busy;

    public VaultOverflowBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public int overflowOrder() {
        return 1;
    }

    @Override
    public ItemStack overflow(ItemStack rest, boolean simulate) {
        if (busy || level == null)
            return rest;
        IItemHandler target = frontInventory();
        if (target == null)
            return rest;
        busy = true;
        try {
            return ItemHandlerHelper.insertItemStacked(target, rest, simulate);
        } finally {
            busy = false;
        }
    }

    private boolean hasTarget() {
        return frontInventory() != null;
    }

    @Override
    public List<MutableComponent> readout() {
        return List.of(Component.translatable(KEY + (hasTarget() ? "overflow.ready" : "overflow.none")));
    }

    @Override
    protected void addDetails(List<Component> tooltip) {
        tooltip.add(line(Component.translatable(KEY + (hasTarget() ? "overflow.ready" : "overflow.none")),
            hasTarget() ? ChatFormatting.GREEN : ChatFormatting.RED));
    }
}
