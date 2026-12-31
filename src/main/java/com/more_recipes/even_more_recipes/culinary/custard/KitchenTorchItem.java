package com.more_recipes.even_more_recipes.culinary.custard;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Torches a Creme Brulee: stays in the crafting grid (one use worn off) or in a Deployer's hand. */
public class KitchenTorchItem extends Item {

    public KitchenTorchItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean hasCraftingRemainingItem(ItemStack stack) {
        return stack.getDamageValue() + 1 < stack.getMaxDamage();
    }

    @Override
    public ItemStack getCraftingRemainingItem(ItemStack stack) {
        if (!hasCraftingRemainingItem(stack))
            return ItemStack.EMPTY;
        ItemStack worn = stack.copy();
        worn.setDamageValue(stack.getDamageValue() + 1);
        return worn;
    }
}
