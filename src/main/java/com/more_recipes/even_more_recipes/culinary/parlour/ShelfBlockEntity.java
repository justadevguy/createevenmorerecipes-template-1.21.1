package com.more_recipes.even_more_recipes.culinary.parlour;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;

/** The synced slots of the Sundae Counter, the Dessert Display Case and the Candy Jar; the block ({@link ShelfKind}) decides the rules. */
public class ShelfBlockEntity extends BlockEntity {

    private final ItemStackHandler inv;

    public ShelfBlockEntity(BlockPos pos, BlockState state) {
        super(Parlour.SHELF_BE.get(), pos, state);
        ShelfKind kind = (ShelfKind) state.getBlock();
        inv = new ItemStackHandler(kind.slots()) {
            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return kind.accepts(this, slot, stack);
            }

            @Override
            public int getSlotLimit(int slot) {
                return kind.slotLimit();
            }

            @Override
            protected void onContentsChanged(int slot) {
                sync();
            }
        };
    }

    private void sync() {
        setChanged();
        if (level != null) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        }
    }

    public ItemStackHandler handler() {
        return inv;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Items", inv.serializeNBT(registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        inv.deserializeNBT(registries, tag.getCompound("Items"));
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
