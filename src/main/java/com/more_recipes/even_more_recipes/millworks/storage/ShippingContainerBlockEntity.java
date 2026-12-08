package com.more_recipes.even_more_recipes.millworks.storage;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;

/** 54 slots; one block entity type for the bare and all painted containers. */
public class ShippingContainerBlockEntity extends BlockEntity implements MenuProvider {

    private final SimpleContainer inv = new SimpleContainer(MillStorage.CONTAINER_SLOTS) {
        @Override
        public boolean stillValid(Player player) {
            return Container.stillValidBlockEntity(ShippingContainerBlockEntity.this, player);
        }

        @Override
        public void setChanged() {
            super.setChanged();
            ShippingContainerBlockEntity.this.setChanged();
            if (level != null && !level.isClientSide)
                level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        }
    };
    private final IItemHandler handler = MillStorage.wrap(inv);

    public ShippingContainerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public SimpleContainer inventory() {
        return inv;
    }

    public IItemHandler handler() {
        return handler;
    }

    public int usedSlots() {
        int used = 0;
        for (ItemStack stack : inv.getItems())
            if (!stack.isEmpty())
                used++;
        return used;
    }

    @Override
    public Component getDisplayName() {
        return getBlockState().getBlock().getName();
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory playerInventory, Player player) {
        return ChestMenu.sixRows(id, playerInventory, inv);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Items", inv.createTag(registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        inv.fromTag(tag.getList("Items", 10), registries);
    }
}
