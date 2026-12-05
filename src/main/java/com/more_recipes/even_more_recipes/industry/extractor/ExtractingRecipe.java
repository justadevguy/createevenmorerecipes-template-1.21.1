package com.more_recipes.even_more_recipes.industry.extractor;

import java.util.List;

import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * The Enchantment Extractor's one recipe ({@code createevenmorerecipes:enchantment_extracting}): a Book (and Lapis
 * Lazuli, one per enchantment) turns the enchantments of an item into an Enchanted Book. Create's standard processing
 * JSON; {@code processing_time} is in ticks at 16 RPM and the ingredients and results only describe the recipe for JEI
 * and Production Ports. The enchanted item itself can be anything, so {@link EnchantmentExtractorBlockEntity} does the
 * matching and the results.
 */
public class ExtractingRecipe extends StandardProcessingRecipe<SingleRecipeInput> {

    public ExtractingRecipe(ProcessingRecipeParams params) {
        super(Extractors.EXTRACTING, params);
    }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return false;
    }

    @Override
    public List<String> validate() {
        List<String> errors = super.validate();
        if (ingredients.size() != 2)
            errors.add("Enchantment extracting lists exactly two ingredients: the Book and the Lapis Lazuli.");
        return errors;
    }

    @Override
    protected int getMaxInputCount() {
        return 2;
    }

    @Override
    protected int getMaxOutputCount() {
        return 1;
    }

    @Override
    protected int getMaxFluidInputCount() {
        return 0;
    }

    @Override
    protected int getMaxFluidOutputCount() {
        return 0;
    }

    @Override
    protected boolean canSpecifyDuration() {
        return true;
    }
}
