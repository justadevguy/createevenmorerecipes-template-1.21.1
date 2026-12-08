package com.more_recipes.even_more_recipes.millworks.steam;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import javax.annotation.Nullable;

import com.more_recipes.even_more_recipes.workshop.trip_hammer.HammerHeads;
import com.more_recipes.even_more_recipes.workshop.trip_hammer.HammeringRecipe;
import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.content.kinetics.press.PressingRecipe;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyRecipe;
import com.simibubi.create.foundation.recipe.RecipeApplier;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * What one Steam Hammer stroke does to a stack: first a {@code createevenmorerecipes:hammering} recipe (all the runs the
 * stack has items for, {@code processing_time} ignored), then Create's {@code create:pressing} (every item of the stack,
 * sequenced assembly steps included).
 */
public final class SteamHammerWork {

    /** What a stroke made of a stack: the products and what is left of the stack. */
    public record Result(List<ItemStack> outputs, ItemStack leftover) {}

    private SteamHammerWork() {}

    /** The result of striking {@code stack} (the whole stack), or null if nothing in the recipes takes it. */
    public static @Nullable Result work(Level level, ItemStack stack) {
        if (stack.isEmpty())
            return null;
        for (RecipeHolder<HammeringRecipe> holder : HammerHeads.recipes(level)) {
            HammeringRecipe recipe = holder.value();
            if (!recipe.matches(stack))
                continue;
            int runs = stack.getCount() / recipe.inputCount();
            if (runs <= 0)
                continue;
            List<ItemStack> out = new ArrayList<>();
            for (int i = 0; i < runs; i++)
                for (ItemStack result : recipe.rollResults(level.random))
                    add(out, result);
            return new Result(out, stack.copyWithCount(stack.getCount() - runs * recipe.inputCount()));
        }
        Optional<RecipeHolder<PressingRecipe>> pressing =
            SequencedAssemblyRecipe.getRecipe(level, stack, AllRecipeTypes.PRESSING.getType(), PressingRecipe.class);
        if (pressing.isEmpty())
            pressing = AllRecipeTypes.PRESSING.find(new SingleRecipeInput(stack), level);
        if (pressing.isEmpty())
            return null;
        List<ItemStack> out = new ArrayList<>();
        for (int i = 0; i < stack.getCount(); i++)
            for (ItemStack result : RecipeApplier.applyRecipeOn(level, stack.copyWithCount(1), pressing.get().value(), true))
                add(out, result);
        return new Result(out, ItemStack.EMPTY);
    }

    private static void add(List<ItemStack> out, ItemStack stack) {
        if (stack.isEmpty())
            return;
        for (ItemStack present : out)
            if (ItemStack.isSameItemSameComponents(present, stack)
                && present.getCount() + stack.getCount() <= present.getMaxStackSize()) {
                present.grow(stack.getCount());
                return;
            }
        out.add(stack.copy());
    }
}
