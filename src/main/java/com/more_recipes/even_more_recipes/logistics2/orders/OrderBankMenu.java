package com.more_recipes.even_more_recipes.logistics2.orders;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

/**
 * The slip bank of an Order Remote: vanilla's two-row chest screen (the client opens its own {@code ChestMenu} for the
 * same menu type and the slot order matches), but this server menu only lets Order Slips in and writes the contents
 * back to the remote's item whenever they change.
 */
public class OrderBankMenu extends AbstractContainerMenu {

    public static final int SLOTS = 18;

    private final ItemStack remote;
    private final Container bank;

    public OrderBankMenu(int id, Inventory inventory, ItemStack remote) {
        super(MenuType.GENERIC_9x2, id);
        this.remote = remote;
        this.bank = new Bank(remote);
        for (int row = 0; row < 2; row++)
            for (int col = 0; col < 9; col++)
                addSlot(new SlipSlot(bank, col + row * 9, 8 + col * 18, 18 + row * 18));
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++)
                addSlot(new Slot(inventory, col + row * 9 + 9, 8 + col * 18, 67 + row * 18));
        for (int col = 0; col < 9; col++)
            addSlot(new Slot(inventory, col, 8 + col * 18, 125));
    }

    /** The slips in a remote's bank, in slot order (empty slots included). */
    public static SimpleContainer load(ItemStack remote) {
        SimpleContainer container = new SimpleContainer(SLOTS);
        ItemContainerContents contents = remote.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
        for (int i = 0; i < SLOTS; i++)
            container.setItem(i, i < contents.getSlots() ? contents.getStackInSlot(i).copy() : ItemStack.EMPTY);
        return container;
    }

    @Override
    public boolean stillValid(Player player) {
        return player.getMainHandItem() == remote || player.getOffhandItem() == remote;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem())
            return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        if (index < SLOTS) {
            if (!moveItemStackTo(stack, SLOTS, slots.size(), true))
                return ItemStack.EMPTY;
        } else if (!OrderSlips.isSlip(stack) || !moveItemStackTo(stack, 0, SLOTS, false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty())
            slot.setByPlayer(ItemStack.EMPTY);
        else
            slot.setChanged();
        return copy;
    }

    private static final class SlipSlot extends Slot {

        SlipSlot(Container container, int index, int x, int y) {
            super(container, index, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return OrderSlips.isSlip(stack);
        }
    }

    /** The bank's slots; every change is written to the remote. */
    private static final class Bank extends SimpleContainer {

        private final ItemStack remote;

        Bank(ItemStack remote) {
            super(load(remote).getItems().toArray(new ItemStack[0]));
            this.remote = remote;
        }

        @Override
        public void setChanged() {
            super.setChanged();
            remote.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(getItems()));
        }
    }
}
