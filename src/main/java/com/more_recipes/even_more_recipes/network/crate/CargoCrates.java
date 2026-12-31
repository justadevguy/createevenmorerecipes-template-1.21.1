package com.more_recipes.even_more_recipes.network.crate;

import com.more_recipes.even_more_recipes.network.NetworkTier;
import com.simibubi.create.content.logistics.box.PackageItem;

import com.simibubi.create.AllDataComponents;
import com.simibubi.create.foundation.item.ItemHelper;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Cargo Crates: 27-slot packages packed by the Cargo Packager. Create's packages hold {@link PackageItem#SLOTS} (9);
 * {@code PackageItemCrateMixin} makes {@code PackageItem.getContents} read all 27 slots of a crate and
 * {@code PackagerBlockEntityCrateMixin} lets a Cargo Packager fill 27.
 * <p>
 * Crates are heavy: only Reinforced Chain links, Cargo Frogports and Cargo Postboxes carry them (freight, a Freight
 * Container or Pallet, only Freight ports). Create's own ports
 * refuse them ({@code PackagePortBlockEntityCrateMixin}).
 */
public final class CargoCrates {

    public static final int SLOTS = 27;

    public static boolean isCrate(ItemStack stack) {
        return stack.getItem() instanceof CargoCrateItem;
    }

    /** Whether this is freight: a Freight Container or Pallet, which only Freight ports take. */
    public static boolean isFreight(ItemStack stack) {
        return stack.getItem() instanceof CargoCrateItem crate && crate.isFreight();
    }

    /** A crate holding {@code contents} (any slot count up to {@link #SLOTS}). */
    public static ItemStack containing(ItemStackHandler contents) {
        return containing(NetworkTier.CARGO_CRATE.get(), contents);
    }

    /** A heavy package of the given item type holding {@code contents}. */
    public static ItemStack containing(CargoCrateItem item, ItemStackHandler contents) {
        ItemStack crate = new ItemStack(item);
        crate.set(AllDataComponents.PACKAGE_CONTENTS, ItemHelper.containerContentsFromHandler(contents));
        return crate;
    }

    /** How many slots {@code PackageItem.getContents} should read for this box. */
    public static int slotsFor(ItemStack box, int original) {
        return box.getItem() instanceof CargoCrateItem crate ? crate.slots() : original;
    }

    private CargoCrates() {}
}
