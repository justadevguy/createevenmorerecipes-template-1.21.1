package com.more_recipes.even_more_recipes.postal.shop;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/**
 * The owner's screen of a shop: vanilla's three-row chest screen (the client opens its own {@code ChestMenu} of the same
 * type, so the slot order is what matters). Row 1 is the stock, row 2 the earnings (take only), row 3 holds the two ghost
 * slots of the trade: slot 21 the goods, slot 23 the price. Clicking a ghost slot with a stack on the cursor copies it (left
 * click: the whole cursor count; right click: one); with an empty cursor a left click clears it and a right click adds one.
 * The other row-3 slots do nothing.
 */
public class ShopMenu extends AbstractContainerMenu {

    public static final int GOODS_SLOT = 21;
    public static final int PRICE_SLOT = 23;
    private static final int CONTAINER_SLOTS = 27;

    private final ShopBlockEntity shop;
    private final SimpleContainer ghosts = new SimpleContainer(2);
    private final SimpleContainer unused = new SimpleContainer(CONTAINER_SLOTS);

    public ShopMenu(int id, Inventory inventory, ShopBlockEntity shop) {
        super(MenuType.GENERIC_9x3, id);
        this.shop = shop;
        ghosts.setItem(0, shop.goods().copy());
        ghosts.setItem(1, shop.price().copy());
        for (int col = 0; col < 9; col++)
            addSlot(new Slot(shop.stock(), col, 8 + col * 18, 18));
        for (int col = 0; col < 9; col++)
            addSlot(new TakeSlot(shop.earnings(), col, 8 + col * 18, 36));
        for (int col = 0; col < 9; col++) {
            if (col == 3)
                addSlot(new LockedSlot(ghosts, 0, 8 + col * 18, 54));
            else if (col == 5)
                addSlot(new LockedSlot(ghosts, 1, 8 + col * 18, 54));
            else
                addSlot(new LockedSlot(unused, 18 + col, 8 + col * 18, 54));
        }
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++)
                addSlot(new Slot(inventory, col + row * 9 + 9, 8 + col * 18, 85 + row * 18));
        for (int col = 0; col < 9; col++)
            addSlot(new Slot(inventory, col, 8 + col * 18, 143));
    }

    @Override
    public void clicked(int slotId, int button, ClickType clickType, Player player) {
        if (slotId == GOODS_SLOT || slotId == PRICE_SLOT) {
            ghostClick(slotId == GOODS_SLOT, button, clickType);
            return;
        }
        if (slotId >= 18 && slotId < CONTAINER_SLOTS)
            return;
        super.clicked(slotId, button, clickType, player);
    }

    private void ghostClick(boolean isGoods, int button, ClickType clickType) {
        if (clickType != ClickType.PICKUP)
            return;
        ItemStack carried = getCarried();
        ItemStack current = isGoods ? shop.goods() : shop.price();
        ItemStack next;
        if (!carried.isEmpty()) {
            next = carried.copyWithCount(button == 1 ? 1 : Math.min(carried.getCount(), carried.getMaxStackSize()));
        } else if (button == 1 && !current.isEmpty()) {
            next = current.copyWithCount(current.getCount() >= current.getMaxStackSize() ? 1 : current.getCount() + 1);
        } else {
            next = ItemStack.EMPTY;
        }
        if (isGoods)
            shop.setGoods(next);
        else
            shop.setPrice(next);
        ghosts.setItem(isGoods ? 0 : 1, next.copy());
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (index >= 18 && index < CONTAINER_SLOTS)
            return ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (!slot.hasItem())
            return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        if (index < 18) {
            if (!moveItemStackTo(stack, CONTAINER_SLOTS, slots.size(), true))
                return ItemStack.EMPTY;
        } else if (!moveItemStackTo(stack, 0, ShopBlockEntity.STOCK, false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty())
            slot.setByPlayer(ItemStack.EMPTY);
        else
            slot.setChanged();
        return copy;
    }

    @Override
    public boolean stillValid(Player player) {
        return shop.getLevel() != null && !shop.isRemoved() && shop.getLevel().getBlockEntity(shop.getBlockPos()) == shop
            && SableCompat.distanceSqr(shop.getLevel(), player.position(), Vec3.atCenterOf(shop.getBlockPos())) <= 64.0;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        if (!player.level().isClientSide)
            shop.scheduleRestock(20);
    }

    /** Stock-style slot that only lets items out. */
    private static final class TakeSlot extends Slot {

        TakeSlot(Container container, int index, int x, int y) {
            super(container, index, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return false;
        }
    }

    /** A slot that shows a stack (or nothing) and never takes or gives one. */
    private static final class LockedSlot extends Slot {

        LockedSlot(Container container, int index, int x, int y) {
            super(container, index, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return false;
        }

        @Override
        public boolean mayPickup(Player player) {
            return false;
        }
    }
}
