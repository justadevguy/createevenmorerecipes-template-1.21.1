package com.more_recipes.even_more_recipes.storagekit;

import java.util.List;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** The chest window, but its slots keep to what the block takes. The client shows vanilla's, the server decides. */
class StorageMenu extends ChestMenu {

    private static final List<MenuType<ChestMenu>> TYPES = List.of(MenuType.GENERIC_9x1, MenuType.GENERIC_9x2, MenuType.GENERIC_9x3,
        MenuType.GENERIC_9x4, MenuType.GENERIC_9x5, MenuType.GENERIC_9x6);

    StorageMenu(int id, Inventory inventory, StorageBlockEntity store) {
        super(TYPES.get(store.getContainerSize() / 9 - 1), id, inventory, store, store.getContainerSize() / 9);
    }

    @Override
    protected Slot addSlot(Slot slot) {
        if (!(slot.container instanceof StorageBlockEntity store))
            return super.addSlot(slot);
        return super.addSlot(new Slot(store, slot.getContainerSlot(), slot.x, slot.y) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return store.canPlaceItem(getContainerSlot(), stack);
            }
        });
    }
}
