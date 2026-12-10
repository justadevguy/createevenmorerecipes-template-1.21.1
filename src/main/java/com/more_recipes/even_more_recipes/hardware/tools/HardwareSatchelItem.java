package com.more_recipes.even_more_recipes.hardware.tools;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;

/**
 * 9-slot satchel for hardware parts (nails, rivets, bolts, rods, wire, springs, offcuts).
 * Automatically feeds Nail Guns, Rivet Guns, and Bolt Drivers from the player's inventory.
 */
public class HardwareSatchelItem extends Item {

    public static final int SLOTS = 9;
    public static final TagKey<Item> HARDWARE_PARTS = TagKey.create(Registries.ITEM,
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "hardware_parts"));

    public HardwareSatchelItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            player.openMenu(new SimpleMenuProvider(
                (id, inv, p) -> new ChestMenu(MenuType.GENERIC_9x1, id, inv, new SatchelContainer(stack), 1),
                stack.getHoverName()));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    public static int countInSatchels(Player player, Item item) {
        int total = 0;
        for (ItemStack invStack : player.getInventory().items) {
            if (invStack.getItem() instanceof HardwareSatchelItem) {
                ItemContainerContents contents = invStack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
                for (ItemStack slot : contents.nonEmptyItems()) {
                    if (slot.is(item)) {
                        total += slot.getCount();
                    }
                }
            }
        }
        return total;
    }

    public static int removeFromSatchels(Player player, Item item, int amount) {
        int remaining = amount;
        for (ItemStack invStack : player.getInventory().items) {
            if (remaining <= 0) {
                break;
            }
            if (!(invStack.getItem() instanceof HardwareSatchelItem)) {
                continue;
            }
            ItemContainerContents contents = invStack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
            NonNullList<ItemStack> items = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
            contents.copyInto(items);
            boolean changed = false;
            for (int i = 0; i < SLOTS && remaining > 0; i++) {
                ItemStack slot = items.get(i);
                if (slot.is(item)) {
                    int take = Math.min(remaining, slot.getCount());
                    slot.shrink(take);
                    remaining -= take;
                    changed = true;
                }
            }
            if (changed) {
                invStack.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(items));
            }
        }
        return remaining;
    }

    private static final class SatchelContainer extends SimpleContainer {

        private final ItemStack satchel;

        SatchelContainer(ItemStack satchel) {
            super(SLOTS);
            this.satchel = satchel;
            ItemContainerContents contents = satchel.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
            NonNullList<ItemStack> items = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
            contents.copyInto(items);
            for (int i = 0; i < SLOTS; i++) {
                setItem(i, items.get(i));
            }
        }

        @Override
        public boolean canPlaceItem(int slot, ItemStack stack) {
            return stack.is(HARDWARE_PARTS);
        }

        @Override
        public void setChanged() {
            super.setChanged();
            List<ItemStack> list = new ArrayList<>(SLOTS);
            for (int i = 0; i < SLOTS; i++) {
                list.add(getItem(i));
            }
            satchel.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(list));
        }

        @Override
        public void stopOpen(Player player) {
            super.stopOpen(player);
            setChanged();
        }
    }
}
