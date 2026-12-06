package com.more_recipes.even_more_recipes.frontier.copper_tools;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

/**
 * A Copper Tool with some oxidation and Create's Sand Paper (or Red Sand Paper) make the tool one stage cleaner
 * (waxed stays waxed). The sandpaper stays in the grid with 1 damage and is gone when that wears it out.
 */
public class CopperToolSandingRecipe extends CustomRecipe {

    public CopperToolSandingRecipe(CraftingBookCategory category) {
        super(category);
    }

    private static boolean isSandPaper(ItemStack stack) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return id.getNamespace().equals("create") && (id.getPath().equals("sand_paper") || id.getPath().equals("red_sand_paper"));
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
        boolean paper = false;
        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (stack.isEmpty())
                continue;
            if (stack.getItem() instanceof CopperTool && tool.isEmpty() && CopperTool.stage(stack) > 0)
                tool = stack;
            else if (isSandPaper(stack) && !paper)
                paper = true;
            else
                return ItemStack.EMPTY;
        }
        return tool.isEmpty() || !paper ? ItemStack.EMPTY : CopperTool.withStage(tool, CopperTool.stage(tool) - 1);
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
        NonNullList<ItemStack> remaining = NonNullList.withSize(input.size(), ItemStack.EMPTY);
        for (int i = 0; i < remaining.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (isSandPaper(stack)) {
                ItemStack worn = stack.copyWithCount(1);
                worn.setDamageValue(worn.getDamageValue() + 1);
                remaining.set(i, worn.getDamageValue() >= worn.getMaxDamage() ? ItemStack.EMPTY : worn);
            } else {
                remaining.set(i, stack.getCraftingRemainingItem());
            }
        }
        return remaining;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return CopperTools.SANDING_SERIALIZER.get();
    }
}
