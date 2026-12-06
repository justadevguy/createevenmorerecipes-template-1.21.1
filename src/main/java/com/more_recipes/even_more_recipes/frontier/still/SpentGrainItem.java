package com.more_recipes.even_more_recipes.frontier.still;

import org.jetbrains.annotations.Nullable;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;

/** Spent Grain, what is left in the Pot Still after Mash is distilled: a poor furnace fuel (50 ticks) and drum compost. */
public class SpentGrainItem extends Item {

    /** Furnace burn time in ticks. */
    public static final int BURN_TIME = 50;

    public SpentGrainItem(Properties properties) {
        super(properties);
    }

    @Override
    public int getBurnTime(ItemStack stack, @Nullable RecipeType<?> recipeType) {
        return BURN_TIME;
    }
}
