package com.more_recipes.even_more_recipes.bitsbobs.storage;

import org.jetbrains.annotations.Nullable;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.SlotItemHandler;

/** Four rows of nine slots that take only parts and packs (the handler says so on both sides), above the player inventory. */
public class PartsCabinetMenu extends AbstractContainerMenu {

    public static final int ROWS = 4;
    public static final int WIDTH = 176, HEIGHT = 186, INV_Y = 104;

    private final IItemHandler inv;
    @Nullable
    private final PartsCabinetBlockEntity cabinet;

    /** Client constructor. */
    public PartsCabinetMenu(int id, Inventory playerInventory, IItemHandler inv) {
        this(id, playerInventory, inv, null);
    }

    public PartsCabinetMenu(int id, Inventory playerInventory, IItemHandler inv, @Nullable PartsCabinetBlockEntity cabinet) {
        super(BitsStorage.PARTS_CABINET_MENU.get(), id);
        this.inv = inv;
        this.cabinet = cabinet;
        for (int row = 0; row < ROWS; row++)
            for (int col = 0; col < 9; col++)
                addSlot(new SlotItemHandler(inv, col + row * 9, 8 + col * 18, 18 + row * 18));
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++)
                addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, INV_Y + row * 18));
        for (int col = 0; col < 9; col++)
            addSlot(new Slot(playerInventory, col, 8 + col * 18, INV_Y + 58));
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (slot == null || !slot.hasItem())
            return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack result = stack.copy();
        int containerEnd = ROWS * 9;
        if (index < containerEnd) {
            if (!moveItemStackTo(stack, containerEnd, slots.size(), true))
                return ItemStack.EMPTY;
        } else if (!moveItemStackTo(stack, 0, containerEnd, false)) {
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
        if (cabinet == null || cabinet.getLevel() == null)
            return true;
        return stillValid(ContainerLevelAccess.create(cabinet.getLevel(), cabinet.getBlockPos()), player, BitsStorage.PARTS_CABINET.get());
    }
}
