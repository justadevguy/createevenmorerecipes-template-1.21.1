package com.more_recipes.even_more_recipes.frontier.glassworks;

import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * Glassblowing ({@code createevenmorerecipes:glassblowing}) in the Glassworks: up to two kinds of item ingredient (a
 * repeated entry is a count), at most one fluid ingredient, up to two results, an optional {@code heat_requirement}
 * (Create's {@code heated} / {@code superheated}: the heater under the Glassworks must give it) and a
 * {@code processing_time} in ticks at 16 RPM. Create's standard processing JSON.
 */
public class GlassblowingRecipe extends StandardProcessingRecipe<SingleRecipeInput> {

    /** Most item ingredient entries one recipe may list (a batch is a repeated entry per item). */
    public static final int MAX_INPUTS = 16;
    /** Most different item ingredients one recipe may list. */
    public static final int MAX_KINDS = 2;

    public GlassblowingRecipe(ProcessingRecipeParams params) {
        super(Glassworks.GLASSBLOWING, params);
    }

    /** The Glassworks matches by its own inventories, not through a recipe input. */
    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return false;
    }

    /** How many different item ingredients the recipe lists (repeated identical entries count once). */
    public int kinds() {
        List<Ingredient> distinct = new ArrayList<>();
        for (Ingredient ingredient : ingredients) {
            boolean seen = false;
            for (Ingredient other : distinct)
                if (ItemStack.listMatches(List.of(other.getItems()), List.of(ingredient.getItems()))) {
                    seen = true;
                    break;
                }
            if (!seen)
                distinct.add(ingredient);
        }
        return distinct.size();
    }

    @Override
    public List<String> validate() {
        List<String> errors = super.validate();
        if (ingredients.isEmpty())
            errors.add("Glassblowing needs at least one item ingredient.");
        else if (kinds() > MAX_KINDS)
            errors.add("Glassblowing takes at most " + MAX_KINDS + " different item ingredients, not " + kinds() + ".");
        if (results.isEmpty())
            errors.add("Glassblowing needs at least one item result.");
        return errors;
    }

    @Override
    protected int getMaxInputCount() {
        return MAX_INPUTS;
    }

    @Override
    protected int getMaxOutputCount() {
        return 2;
    }

    @Override
    protected int getMaxFluidInputCount() {
        return 1;
    }

    @Override
    protected int getMaxFluidOutputCount() {
        return 0;
    }

    @Override
    protected boolean canRequireHeat() {
        return true;
    }

    @Override
    protected boolean canSpecifyDuration() {
        return true;
    }
}
