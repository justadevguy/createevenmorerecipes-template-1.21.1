package com.more_recipes.even_more_recipes.postal.shelf;

import javax.annotation.Nullable;

import com.more_recipes.even_more_recipes.postal.PostalMail;
import com.simibubi.create.content.logistics.box.PackageItem;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.wrapper.InvWrapper;

/** Six package slots (two rows of three) shown on the shelf. Never opens a menu; hoppers and Frogports use it as a container. */
public class PackageShelfBlockEntity extends RandomizableContainerBlockEntity {

    public static final int SLOTS = 6;

    private NonNullList<ItemStack> items = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
    private final IItemHandler handler = new InvWrapper(this) {
        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return PackageItem.isPackage(stack) ? super.insertItem(slot, stack, simulate) : stack;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return PackageItem.isPackage(stack);
        }
    };

    public PackageShelfBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event, BlockEntityType<PackageShelfBlockEntity> type) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.handler);
    }

    /** Slot 0-2 is the bottom row, 3-5 the top row, left to right as seen from the front. */
    public ItemStack stackAt(int slot) {
        return items.get(slot);
    }

    /** The first free slot at or after {@code preferred}, wrapping round; -1 when full. */
    public int freeSlot(int preferred) {
        for (int i = 0; i < SLOTS; i++) {
            int slot = (preferred + i) % SLOTS;
            if (items.get(slot).isEmpty())
                return slot;
        }
        return -1;
    }

    /** The last filled slot at or before {@code preferred} (checks {@code preferred} first), wrapping round; -1 when empty. */
    public int filledSlot(int preferred) {
        for (int i = 0; i < SLOTS; i++) {
            int slot = (preferred - i + SLOTS) % SLOTS;
            if (!items.get(slot).isEmpty())
                return slot;
        }
        return -1;
    }

    @Override
    public void setChanged() {
        super.setChanged();
        if (level != null && !level.isClientSide)
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    @Override
    public int getContainerSize() {
        return SLOTS;
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return PackageItem.isPackage(stack);
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable(PostalMail.PACKAGE_SHELF.get().getDescriptionId());
    }

    @Override
    protected NonNullList<ItemStack> getItems() {
        return items;
    }

    @Override
    protected void setItems(NonNullList<ItemStack> items) {
        this.items = items;
    }

    /** The shelf has no screen. */
    @Override
    @Nullable
    protected AbstractContainerMenu createMenu(int id, Inventory inventory) {
        return null;
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        items = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, items, registries);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, items, registries);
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
