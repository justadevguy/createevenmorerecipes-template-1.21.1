package com.more_recipes.even_more_recipes.frontier.tanning;

import org.jetbrains.annotations.Nullable;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;

/** Bark, the Debarker's by-product: steeped into Tannin, composted, made into Bark Mulch, or burned (100 ticks). */
public class BarkItem extends Item {

    /** Furnace burn time in ticks (a stick burns 100). Not in {@code furnace_fuels.json}, which is generated. */
    public static final int BURN_TIME = 100;

    public BarkItem(Properties properties) {
        super(properties);
    }

    @Override
    public int getBurnTime(ItemStack stack, @Nullable RecipeType<?> recipeType) {
        return BURN_TIME;
    }
}
