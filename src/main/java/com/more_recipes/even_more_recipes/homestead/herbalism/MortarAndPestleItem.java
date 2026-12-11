package com.more_recipes.even_more_recipes.homestead.herbalism;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Reusable crafting container item for herbal poultices, salves, and tonics.
 */
public class MortarAndPestleItem extends Item {

    public MortarAndPestleItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean hasCraftingRemainingItem(ItemStack stack) {
        return true;
    }

    @Override
    public ItemStack getCraftingRemainingItem(ItemStack stack) {
        return stack.copy();
    }
}
