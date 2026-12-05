package com.more_recipes.even_more_recipes.kinetic.actors;

import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

/**
 * A Steel Drill and an Enchanted Book holding Fortune or Silk Touch make that drill with the enchantment, replacing
 * any it had. Nothing else may be in the grid, and a book that would change nothing doesn't match.
 */
public class SteelDrillEnchantRecipe extends CustomRecipe {

    public SteelDrillEnchantRecipe(CraftingBookCategory category) {
        super(category);
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        return result(input) != null;
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        ItemStack result = result(input);
        return result == null ? ItemStack.EMPTY : result;
    }

    private static ItemStack result(CraftingInput input) {
        ItemStack drill = ItemStack.EMPTY;
        ItemStack book = ItemStack.EMPTY;
        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (stack.isEmpty())
                continue;
            if (stack.is(SteelActors.STEEL_DRILL_ITEM.get()) && drill.isEmpty())
                drill = stack;
            else if (stack.is(Items.ENCHANTED_BOOK) && book.isEmpty())
                book = stack;
            else
                return null;
        }
        if (drill.isEmpty() || book.isEmpty())
            return null;
        DrillEnchantment enchantment = DrillEnchantment.fromBook(book).orElse(null);
        if (enchantment == null || enchantment.equals(drill.get(SteelActors.DRILL_ENCHANTMENT)))
            return null;
        ItemStack result = drill.copyWithCount(1);
        result.set(SteelActors.DRILL_ENCHANTMENT, enchantment);
        return result;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return SteelActors.DRILL_ENCHANT_SERIALIZER.get();
    }
}
