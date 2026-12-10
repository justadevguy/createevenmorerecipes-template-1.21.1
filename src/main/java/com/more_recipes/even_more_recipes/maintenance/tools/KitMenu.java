package com.more_recipes.even_more_recipes.maintenance.tools;

import com.more_recipes.even_more_recipes.maintenance.BuffItem;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * The Maintenance Kit's menu: a one-row chest menu (shown by the vanilla chest screen) whose 9 slots take buff items
 * only, and whose hotbar slot holding the kit is locked so the kit cannot move while open.
 */
public class KitMenu extends ChestMenu {

    private final int heldSlot;
    private final ItemStack kit;

    public KitMenu(int id, Inventory inventory, Container container, int heldSlot, ItemStack kit) {
        super(MaintenanceTools.KIT_MENU.get(), id, inventory, container, 1);
        this.heldSlot = heldSlot;
        this.kit = kit;
        for (int i = 0; i < MaintenanceKitItem.SLOTS; i++) {
            Slot old = slots.get(i);
            replace(i, new Slot(container, i, old.x, old.y) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return stack.getItem() instanceof BuffItem;
                }
            });
        }
        if (heldSlot >= 0 && heldSlot < 9) {
            int index = MaintenanceKitItem.SLOTS + 27 + heldSlot;
            Slot old = slots.get(index);
            replace(index, new Slot(inventory, heldSlot, old.x, old.y) {
                @Override
                public boolean mayPickup(Player player) {
                    return false;
                }

                @Override
                public boolean mayPlace(ItemStack stack) {
                    return false;
                }
            });
        }
    }

    /** Client side: an empty container of the right size; the server syncs the contents. */
    public static KitMenu client(int id, Inventory inventory, RegistryFriendlyByteBuf buf) {
        return new KitMenu(id, inventory, new SimpleContainer(MaintenanceKitItem.SLOTS), buf.readVarInt(), ItemStack.EMPTY);
    }

    private void replace(int index, Slot slot) {
        slot.index = index;
        slots.set(index, slot);
    }

    @Override
    public boolean stillValid(Player player) {
        if (kit.isEmpty())
            return true;
        ItemStack held = heldSlot >= 0 ? player.getInventory().getItem(heldSlot) : player.getOffhandItem();
        return held == kit;
    }
}
