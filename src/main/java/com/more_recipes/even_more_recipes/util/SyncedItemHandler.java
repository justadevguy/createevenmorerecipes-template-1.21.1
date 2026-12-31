package com.more_recipes.even_more_recipes.util;

import com.simibubi.create.foundation.blockEntity.SyncedBlockEntity;

import net.neoforged.neoforge.items.ItemStackHandler;

/** An item handler whose owner saves and syncs to the client on every change ({@code setChanged(); sendData();}). */
public class SyncedItemHandler extends ItemStackHandler {

    private final SyncedBlockEntity owner;

    public SyncedItemHandler(int size, SyncedBlockEntity owner) {
        super(size);
        this.owner = owner;
    }

    @Override
    protected void onContentsChanged(int slot) {
        owner.setChanged();
        owner.sendData();
    }
}
