package com.more_recipes.even_more_recipes.culinary.parlour;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;

/** A block whose contents live in a {@link ShelfBlockEntity}: how many slots it has and what each one takes. */
public interface ShelfKind {

    int slots();

    int slotLimit();

    boolean accepts(IItemHandler inv, int slot, ItemStack stack);
}
