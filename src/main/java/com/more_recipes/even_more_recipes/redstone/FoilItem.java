package com.more_recipes.even_more_recipes.redstone;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** A plain item with the enchantment glint (the charged lattices). */
public class FoilItem extends Item {

    public FoilItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }
}
