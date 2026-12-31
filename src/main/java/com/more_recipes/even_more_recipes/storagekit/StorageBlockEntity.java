package com.more_recipes.even_more_recipes.storagekit;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.wrapper.InvWrapper;

public class StorageBlockEntity extends BaseContainerBlockEntity {

    private final StorageSpec spec;
    private final IItemHandler handler;
    private NonNullList<ItemStack> items;

    public StorageBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        spec = ((StorageBlock) state.getBlock()).spec();
        items = NonNullList.withSize(spec.slots(), ItemStack.EMPTY);
        handler = new InvWrapper(this);
    }

    public StorageSpec spec() {
        return spec;
    }

    public IItemHandler handler() {
        return handler;
    }

    /** The items to show, one for each place: slot by slot, or with a window the first ones in it. */
    public List<ItemStack> shown() {
        return (spec.window() ? items.stream().filter(stack -> !stack.isEmpty()) : items.stream()).limit(spec.places()).toList();
    }

    /** A click with an item in hand, or without one; false when nothing moved. */
    boolean click(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (held.isEmpty()) {
            for (int slot = items.size() - 1; slot >= 0; slot--) {
                ItemStack taken = handler.extractItem(slot, spec.limit(), false);
                if (!taken.isEmpty()) {
                    ItemHandlerHelper.giveItemToPlayer(player, taken);
                    return true;
                }
            }
            return false;
        }
        ItemStack rest = ItemHandlerHelper.insertItem(handler, held.copy(), false);
        int moved = held.getCount() - rest.getCount();
        held.consume(moved, player);
        return moved > 0;
    }

    @Override
    public int getContainerSize() {
        return spec.slots();
    }

    @Override
    public int getMaxStackSize() {
        return spec.limit();
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return spec.accepts(stack);
    }

    @Override
    protected Component getDefaultName() {
        return getBlockState().getBlock().getName();
    }

    @Override
    protected NonNullList<ItemStack> getItems() {
        return items;
    }

    @Override
    protected void setItems(NonNullList<ItemStack> items) {
        this.items = items;
    }

    @Override
    protected AbstractContainerMenu createMenu(int id, Inventory inventory) {
        return new StorageMenu(id, inventory, this);
    }

    @Override
    public void setChanged() {
        super.setChanged();
        if (spec.places() > 0 && level != null && !level.isClientSide)
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        items = NonNullList.withSize(spec.slots(), ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, items, registries);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, items, registries);
    }

    /** Only what is shown goes to the client. */
    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        if (spec.places() > 0) {
            NonNullList<ItemStack> shown = NonNullList.withSize(spec.slots(), ItemStack.EMPTY);
            List<ItemStack> stacks = shown();
            for (int i = 0; i < stacks.size(); i++)
                shown.set(i, stacks.get(i));
            ContainerHelper.saveAllItems(tag, shown, registries);
        }
        return tag;
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
