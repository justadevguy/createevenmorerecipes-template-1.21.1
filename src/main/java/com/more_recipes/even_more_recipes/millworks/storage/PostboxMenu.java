package com.more_recipes.even_more_recipes.millworks.storage;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Outgoing (9), address paper (1) and incoming (18, take only) areas above the player inventory. */
public class PostboxMenu extends AbstractContainerMenu {

    public static final int LABEL_OUT_Y = 18, OUT_Y = 28, ADDRESS_Y = 60, IN_LABEL_Y = 82, IN_Y = 92, INV_Y = 142;
    public static final int WIDTH = 176, HEIGHT = 224;

    private final Container container;

    public PostboxMenu(int id, Inventory playerInventory, Container container) {
        super(MillStorage.POSTBOX_MENU.get(), id);
        this.container = container;
        checkContainerSize(container, PostboxBlockEntity.SLOTS);
        container.startOpen(playerInventory.player);
        for (int i = 0; i < MillStorage.POSTBOX_OUT; i++)
            addSlot(new Slot(container, i, 8 + i * 18, OUT_Y));
        addSlot(new Slot(container, PostboxBlockEntity.ADDRESS, 8, ADDRESS_Y) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.is(Items.PAPER);
            }

            @Override
            public int getMaxStackSize() {
                return 1;
            }
        });
        for (int i = 0; i < MillStorage.POSTBOX_IN; i++)
            addSlot(new Slot(container, PostboxBlockEntity.IN_START + i, 8 + (i % 9) * 18, IN_Y + (i / 9) * 18) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return false;
                }
            });
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++)
                addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, INV_Y + row * 18));
        for (int col = 0; col < 9; col++)
            addSlot(new Slot(playerInventory, col, 8 + col * 18, INV_Y + 58));
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (slot == null || !slot.hasItem())
            return result;
        ItemStack stack = slot.getItem();
        result = stack.copy();
        int containerEnd = PostboxBlockEntity.SLOTS;
        if (index < containerEnd) {
            if (!moveItemStackTo(stack, containerEnd, slots.size(), true))
                return ItemStack.EMPTY;
        } else {
            boolean moved = false;
            if (stack.is(Items.PAPER) && !slots.get(PostboxBlockEntity.ADDRESS).hasItem()) {
                ItemStack one = stack.split(1);
                slots.get(PostboxBlockEntity.ADDRESS).set(one);
                moved = true;
            }
            if (!moved && !moveItemStackTo(stack, 0, MillStorage.POSTBOX_OUT, false))
                return ItemStack.EMPTY;
        }
        if (stack.isEmpty())
            slot.setByPlayer(ItemStack.EMPTY);
        else
            slot.setChanged();
        return result;
    }

    @Override
    public boolean stillValid(Player player) {
        return container.stillValid(player);
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        container.stopOpen(player);
    }
}
