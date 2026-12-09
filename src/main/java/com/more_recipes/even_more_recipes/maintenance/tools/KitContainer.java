package com.more_recipes.even_more_recipes.maintenance.tools;

import com.more_recipes.even_more_recipes.maintenance.BuffItem;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

/** The Maintenance Kit's 9 slots, read from and written back to the kit stack's {@code minecraft:container}. */
public class KitContainer extends SimpleContainer {

    private final ItemStack kit;

    public KitContainer(ItemStack kit) {
        super(MaintenanceKitItem.SLOTS);
        this.kit = kit;
        kit.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(getItems());
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return stack.getItem() instanceof BuffItem;
    }

    @Override
    public void setChanged() {
        super.setChanged();
        kit.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(getItems()));
    }
}
