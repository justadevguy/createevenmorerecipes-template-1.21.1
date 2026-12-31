package com.more_recipes.even_more_recipes.trades.fine;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Holds the lock number of a Locked Gate (0 = no lock). Server side only; nothing ticks. */
public class LockedGateBlockEntity extends BlockEntity {

    private long lock;

    public LockedGateBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public long lock() {
        return lock;
    }

    public void setLock(long lock) {
        this.lock = lock;
        setChanged();
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putLong("Lock", lock);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        lock = tag.getLong("Lock");
    }
}
