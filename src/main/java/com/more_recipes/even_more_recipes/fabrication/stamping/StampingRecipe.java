package com.more_recipes.even_more_recipes.fabrication.stamping;

import java.util.List;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.content.processing.recipe.ProcessingRecipe;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * Stamping ({@code createevenmorerecipes:stamping}), Create's processing JSON with three extra keys (see
 * {@link StampingParams}):
 * <ul>
 * <li>{@code die}: the Stamping Die the press must have fitted (worn 1 per run, never consumed).</li>
 * <li>Ingredients: 1 to 9 item entries, ALL taken from the one stack on the belt or Depot (repeat an entry for a
 * count: six {@code c:ingots/iron} entries need a stack of at least 6 ingots).</li>
 * <li>{@code supply} + {@code supply_count}: an optional item taken from the press's supply slot.</li>
 * <li>Results: up to 4 items, chances allowed (the Offcut is a 10% chanced result). {@code processing_time} is the
 * number of <b>strikes</b> (not ticks); missing or 0 means 1.</li>
 * </ul>
 * Rule for recipe authors: no stamping recipe may take another stamping recipe's result, or a stack would be stamped
 * again on the same belt before it moves on.
 */
public class StampingRecipe extends ProcessingRecipe<SingleRecipeInput, StampingParams> {

    public StampingRecipe(StampingParams params) {
        super(StampingPresses.STAMPING, params);
    }

    public Item die() {
        return params.die;
    }

    /** The supply ingredient, or null when the recipe takes nothing from the supply slot. */
    public Ingredient supply() {
        return params.supply.orElse(null);
    }

    public int supplyCount() {
        return params.supplyCount;
    }

    /** How many items of the belt stack one run takes. */
    public int inputCount() {
        return ingredients.size();
    }

    /** Strikes per run ({@code processing_time}, at least 1). */
    public int strikes() {
        return Math.max(1, getProcessingDuration());
    }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return matches(input.item());
    }

    /** Every ingredient accepts the stack and the stack holds enough for one run. */
    public boolean matches(ItemStack stack) {
        if (ingredients.isEmpty() || stack.getCount() < ingredients.size())
            return false;
        for (Ingredient ingredient : ingredients)
            if (!ingredient.test(stack))
                return false;
        return true;
    }

    /** True if the supply slot holds what one run needs (always true for a recipe without a supply). */
    public boolean supplyAllows(ItemStack supplySlot) {
        Ingredient supply = supply();
        return supply == null || (supplySlot.getCount() >= supplyCount() && supply.test(supplySlot));
    }

    @Override
    public List<String> validate() {
        List<String> errors = super.validate();
        if (ingredients.isEmpty())
            errors.add("Stamping needs at least one item ingredient.");
        if (params.die == net.minecraft.world.item.Items.AIR)
            errors.add("Stamping needs a die.");
        return errors;
    }

    @Override
    protected int getMaxInputCount() {
        return 9;
    }

    @Override
    protected int getMaxOutputCount() {
        return 4;
    }

    @Override
    protected boolean canSpecifyDuration() {
        return true;
    }

    /** Create's serializer with our params. */
    public static class Serializer implements RecipeSerializer<StampingRecipe> {

        private final MapCodec<StampingRecipe> codec = ProcessingRecipe.codec(StampingRecipe::new, StampingParams.CODEC);
        private final StreamCodec<RegistryFriendlyByteBuf, StampingRecipe> streamCodec =
            ProcessingRecipe.streamCodec(StampingRecipe::new, StampingParams.STREAM_CODEC);

        @Override
        public MapCodec<StampingRecipe> codec() {
            return codec;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, StampingRecipe> streamCodec() {
            return streamCodec;
        }
    }
}
