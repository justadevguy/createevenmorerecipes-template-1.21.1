package com.more_recipes.even_more_recipes.frontier2.gear;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;

/**
 * A worn container item: the Satchel (2 rows of any items) and the Quiver (1 row of arrows). The contents live in the vanilla
 * {@code container} component; right-click opens a vanilla chest menu over a container that writes back on every change. The
 * Quiver also feeds bows and crossbows, see {@link GearEvents}.
 */
public class PouchItem extends Item {

    public final int rows;
    public final boolean arrowsOnly;

    public PouchItem(Properties properties, int rows, boolean arrowsOnly) {
        super(properties);
        this.rows = rows;
        this.arrowsOnly = arrowsOnly;
    }

    public int size() {
        return rows * 9;
    }

    /** What the pouch accepts: the Quiver arrows only, the Satchel anything that may sit inside a container item, but no pouches. */
    public boolean accepts(ItemStack stack) {
        if (stack.isEmpty())
            return true;
        if (arrowsOnly)
            return stack.getItem() instanceof ArrowItem;
        return stack.getItem().canFitInsideContainerItems() && !(stack.getItem() instanceof PouchItem);
    }

    /** The stacks of a pouch (a list the length of its size, empty slots included). */
    public static List<ItemStack> read(ItemStack pouch, int size) {
        List<ItemStack> items = new ArrayList<>(size);
        ItemContainerContents contents = pouch.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
        for (int i = 0; i < size; i++)
            items.add(i < contents.getSlots() ? contents.getStackInSlot(i).copy() : ItemStack.EMPTY);
        return items;
    }

    public static void write(ItemStack pouch, List<ItemStack> items) {
        boolean empty = items.stream().allMatch(ItemStack::isEmpty);
        if (empty)
            pouch.remove(DataComponents.CONTAINER);
        else
            pouch.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(items));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            PouchContainer container = new PouchContainer(stack, this);
            MenuType<ChestMenu> type = rows == 1 ? MenuType.GENERIC_9x1 : MenuType.GENERIC_9x2;
            player.openMenu(new SimpleMenuProvider((id, inv, p) -> new PouchMenu(type, id, inv, container, rows, hand, stack),
                stack.getHoverName()));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        int used = 0;
        int total = 0;
        for (ItemStack s : read(stack, size()))
            if (!s.isEmpty()) {
                used++;
                total += s.getCount();
            }
        tooltip.add(Component.translatable(arrowsOnly ? "createevenmorerecipes.quiver.contents" : "createevenmorerecipes.satchel.contents",
            arrowsOnly ? total : used, size()).withStyle(ChatFormatting.GRAY));
    }

    /** The container over the item's component: loads once, writes back on every change. */
    public static class PouchContainer extends SimpleContainer {
        private final ItemStack pouch;
        private final PouchItem item;
        private boolean loading = true;

        public PouchContainer(ItemStack pouch, PouchItem item) {
            super(item.size());
            this.pouch = pouch;
            this.item = item;
            List<ItemStack> items = read(pouch, item.size());
            for (int i = 0; i < items.size(); i++)
                setItem(i, items.get(i));
            loading = false;
        }

        @Override
        public boolean canPlaceItem(int slot, ItemStack stack) {
            return item.accepts(stack);
        }

        @Override
        public void setChanged() {
            super.setChanged();
            if (loading)
                return;
            List<ItemStack> items = new ArrayList<>(getContainerSize());
            for (int i = 0; i < getContainerSize(); i++)
                items.add(getItem(i).copy());
            write(pouch, items);
        }
    }

    /** The vanilla chest menu, closed as soon as the pouch leaves the hand it was opened from. */
    public static class PouchMenu extends ChestMenu {
        private final InteractionHand hand;
        private final ItemStack pouch;

        public PouchMenu(MenuType<?> type, int id, Inventory inventory, PouchContainer container, int rows, InteractionHand hand,
                         ItemStack pouch) {
            super(type, id, inventory, container, rows);
            this.hand = hand;
            this.pouch = pouch;
        }

        @Override
        public boolean stillValid(Player player) {
            return player.getItemInHand(hand) == pouch;
        }
    }
}
