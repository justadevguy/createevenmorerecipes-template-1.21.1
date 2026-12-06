package com.more_recipes.even_more_recipes.frontier.copper_tools;

import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

/** A Copper Tool that is not waxed yet and a Honeycomb make the same tool, waxed (keeps oxidation, damage and enchantments). */
public class CopperToolWaxingRecipe extends CustomRecipe {

    public CopperToolWaxingRecipe(CraftingBookCategory category) {
        super(category);
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        return !result(input).isEmpty();
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        return result(input);
    }

    private static ItemStack result(CraftingInput input) {
        ItemStack tool = ItemStack.EMPTY;
        boolean comb = false;
        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (stack.isEmpty())
                continue;
            if (stack.getItem() instanceof CopperTool && tool.isEmpty() && !CopperTool.isWaxed(stack))
                tool = stack;
            else if (stack.is(Items.HONEYCOMB) && !comb)
                comb = true;
            else
                return ItemStack.EMPTY;
        }
        return tool.isEmpty() || !comb ? ItemStack.EMPTY : CopperTool.waxed(tool);
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return CopperTools.WAXING_SERIALIZER.get();
    }
}
