package com.more_recipes.even_more_recipes.postal.menu;

import com.simibubi.create.content.logistics.box.PackageItem;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * A chest menu (1 to 3 rows) whose container slots take packages only, for every click type (pick up, shift-click, number keys,
 * drag). The client keeps the vanilla chest menu (the type is the same); only the server decides.
 */
public class PackageMenu extends ChestMenu {

    public PackageMenu(int id, Inventory inventory, Container container) {
        super(typeFor(container.getContainerSize() / 9), id, inventory, container, container.getContainerSize() / 9);
    }

    private static MenuType<?> typeFor(int rows) {
        return switch (rows) {
            case 1 -> MenuType.GENERIC_9x1;
            case 2 -> MenuType.GENERIC_9x2;
            default -> MenuType.GENERIC_9x3;
        };
    }

    /** Called by the super constructor: swaps every container slot for a packages-only one (the player's own slots stay). */
    @Override
    protected Slot addSlot(Slot slot) {
        if (!(slot.container instanceof Inventory))
            slot = new PackageSlot(slot.container, slot.getContainerSlot(), slot.x, slot.y);
        return super.addSlot(slot);
    }

    private static class PackageSlot extends Slot {
        PackageSlot(Container container, int index, int x, int y) {
            super(container, index, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return PackageItem.isPackage(stack);
        }
    }
}
