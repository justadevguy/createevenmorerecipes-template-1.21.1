package com.more_recipes.even_more_recipes.containerkit;

import java.util.List;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * The window of a container: a vanilla chest on the client, and on the server a chest whose slots take only what the
 * container holds and whose own slot is locked.
 */
final class ContainerKitMenu extends ChestMenu {

    final ItemStack stack;
    private final InteractionHand hand;
    private final int lockedSlot;

    ContainerKitMenu(int id, Inventory inventory, ContainerItem item, ItemStack stack, InteractionHand hand) {
        super(type(item.spec.rows), id, inventory, contents(item, stack), item.spec.rows);
        this.stack = stack;
        this.hand = hand;
        this.lockedSlot = hand == InteractionHand.MAIN_HAND ? inventory.selected : Inventory.SLOT_OFFHAND;
        for (int i = 0; i < item.size(); i++) {
            Slot old = slots.get(i);
            replace(i, new Slot(getContainer(), i, old.x, old.y) {
                @Override
                public boolean mayPlace(ItemStack placed) {
                    return item.accepts(placed);
                }
            });
        }
        if (hand == InteractionHand.MAIN_HAND) {
            int index = item.size() + 27 + lockedSlot;
            Slot old = slots.get(index);
            replace(index, new Slot(inventory, lockedSlot, old.x, old.y) {
                @Override
                public boolean mayPickup(Player player) {
                    return false;
                }

                @Override
                public boolean mayPlace(ItemStack placed) {
                    return false;
                }
            });
        }
    }

    private static MenuType<ChestMenu> type(int rows) {
        return List.of(MenuType.GENERIC_9x1, MenuType.GENERIC_9x2, MenuType.GENERIC_9x3, MenuType.GENERIC_9x4,
            MenuType.GENERIC_9x5, MenuType.GENERIC_9x6).get(rows - 1);
    }

    private static SimpleContainer contents(ContainerItem item, ItemStack stack) {
        SimpleContainer container = new SimpleContainer(item.size());
        List<ItemStack> items = item.read(stack);
        for (int i = 0; i < items.size(); i++)
            container.setItem(i, items.get(i));
        container.addListener(changed -> item.write(stack, java.util.stream.IntStream.range(0, changed.getContainerSize())
            .mapToObj(i -> changed.getItem(i).copy()).toList()));
        return container;
    }

    private void replace(int index, Slot slot) {
        slot.index = index;
        slots.set(index, slot);
    }

    /** A number key or the offhand key must not swap the open container away. */
    @Override
    public void clicked(int slotId, int button, ClickType click, Player player) {
        if (click == ClickType.SWAP && button == lockedSlot)
            return;
        super.clicked(slotId, button, click, player);
    }

    @Override
    public boolean stillValid(Player player) {
        return player.getItemInHand(hand) == stack;
    }
}
