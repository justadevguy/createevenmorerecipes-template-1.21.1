package com.more_recipes.even_more_recipes.industry.distillation;

import java.util.List;

import com.mojang.serialization.MapCodec;
import com.more_recipes.even_more_recipes.fluids.cold.ColdLevel;
import com.more_recipes.even_more_recipes.gasworks.pressure.PressureLevel;
import com.more_recipes.even_more_recipes.ore_processing.autoclave.AutoclaveHeat;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.content.processing.recipe.ProcessingRecipe;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

/**
 * Distilling ({@code createevenmorerecipes:distilling}): Create's standard processing JSON with exactly one fluid
 * ingredient, no item ingredients, 1 to {@value #MAX_LEVELS} fluid results and up to 2 item results,
 * {@code processing_time} in ticks (progress is 1 per tick at base speed) and a {@code heat_requirement}.
 * <p>
 * <b>Levels.</b> Each fluid result condenses at a tower level (1 = the segment just above the base) named by the
 * optional top-level {@code "levels"} list (one per fluid result, strictly increasing; default result i -> level
 * i + 1). A result whose level has no segment is not produced. The optional {@code "item_levels"} list gives each
 * item result the tower height it needs (0 or absent = always produced). The optional {@code "ultra": true} asks for
 * an Ultra-heated Extreme Blaze Burner (see {@link DistillingParams}), and the optional {@code "vacuum": true} asks
 * for an active Vacuum Segment in the tower (Oil Works).
 * <p>
 * The Distillation Column matches it by its input tank ({@link #matches(FluidStack)}), not through the item-based
 * {@code matches}.
 */
public class DistillingRecipe extends ProcessingRecipe<SingleRecipeInput, DistillingParams> {

    public static final int DEFAULT_TIME = 200;
    /** The tallest tower: the number of levels a recipe can name. */
    public static final int MAX_LEVELS = 8;

    public DistillingRecipe(DistillingParams params) {
        super(Distillation.DISTILLING, params);
    }

    /** The input fluid; the recipe has exactly one. */
    public SizedFluidIngredient input() {
        return fluidIngredients.get(0);
    }

    /** True if the tank content is this recipe's fluid and holds at least one run's worth. */
    public boolean matches(FluidStack stack) {
        return !stack.isEmpty() && input().test(stack);
    }

    /** True if the fluid (of any amount) is this recipe's input. */
    public boolean takes(FluidStack stack) {
        return !stack.isEmpty() && input().ingredient().test(stack);
    }

    public int time() {
        return processingDuration > 0 ? processingDuration : DEFAULT_TIME;
    }

    /** The tower level fluid result i condenses at (1-based; {@code "levels"}, default i + 1). */
    public int levelOf(int fluidResultIndex) {
        List<Integer> levels = params.levels;
        return levels.isEmpty() ? fluidResultIndex + 1 : levels.get(fluidResultIndex);
    }

    /** The tower height item result j needs; 0 = always produced. */
    public int itemLevelOf(int itemResultIndex) {
        List<Integer> levels = params.itemLevels;
        return levels.isEmpty() ? 0 : levels.get(itemResultIndex);
    }

    /** The highest level any fluid result condenses at: the height at which every fluid is produced. */
    public int topLevel() {
        return fluidResults.isEmpty() ? 0 : levelOf(fluidResults.size() - 1);
    }

    /** True if the recipe needs an Ultra-heated Extreme Blaze Burner. */
    public boolean ultra() {
        return params.ultra;
    }

    /** True for a cracking recipe: Ultra heat or a superheated requirement. */
    public boolean isCracking() {
        return ultra() || requiredHeat == HeatCondition.SUPERHEATED;
    }

    /** The heat condition to show and test: Ultra implies superheated. */
    public HeatCondition heat() {
        return ultra() ? HeatCondition.SUPERHEATED : requiredHeat;
    }

    /** The cold the recipe needs from a Cold Plate beside the column, or NONE. */
    public ColdLevel cold() {
        return params.cold;
    }

    /** True if the recipe runs on cold instead of heat. */
    public boolean isCold() {
        return params.cold != ColdLevel.NONE;
    }

    /** True if the recipe needs an active Vacuum Segment in the tower (Oil Works). */
    public boolean vacuum() {
        return params.vacuum;
    }

    /** The pressure the recipe needs from a booster beside the column, or NONE. */
    public PressureLevel pressure() {
        return params.pressure;
    }

    /** True if the heat, cold, vacuum and pressure are enough to run the recipe. */
    public boolean conditionsSatisfied(AutoclaveHeat heat, ColdLevel cold, boolean vacuumActive, PressureLevel pressure) {
        return pressure.satisfies(params.pressure) && conditionsSatisfied(heat, cold, vacuumActive);
    }

    /** True if the heat, cold and vacuum are enough to run the recipe. */
    public boolean conditionsSatisfied(AutoclaveHeat heat, ColdLevel cold, boolean vacuumActive) {
        return (!params.vacuum || vacuumActive) && conditionsSatisfied(heat, cold);
    }

    /** True if the heat under the column and the cold beside it are enough to run the recipe. */
    public boolean conditionsSatisfied(AutoclaveHeat heat, ColdLevel cold) {
        return isCold() ? cold.satisfies(params.cold) : heatSatisfied(heat);
    }

    /** How demanding the recipe is, for preferring the most demanding one that is satisfied: heat rank, or the cold level for a cold recipe. */
    public int rank() {
        return ((isCold() ? params.cold.ordinal() : heatRank()) * 2 + (params.vacuum ? 1 : 0)) * PressureLevel.values().length
            + params.pressure.ordinal();
    }

    /** True if the burner heat under the column is enough to run the recipe. */
    public boolean heatSatisfied(AutoclaveHeat heat) {
        return ultra() ? heat.ultra() : heat.satisfies(requiredHeat);
    }

    /** How hot the recipe runs, for preferring the hottest one a burner satisfies: ultra 3, superheated 2, heated 1, none 0. */
    public int heatRank() {
        if (ultra())
            return 3;
        return switch (requiredHeat) {
            case SUPERHEATED -> 2;
            case HEATED -> 1;
            default -> 0;
        };
    }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return false;
    }

    @Override
    public List<String> validate() {
        List<String> errors = super.validate();
        if (fluidIngredients.size() != 1)
            errors.add("Distilling needs exactly one fluid ingredient, not " + fluidIngredients.size() + ".");
        if (fluidResults.isEmpty())
            errors.add("Distilling needs at least one fluid result.");
        if (params.vacuum && isCold())
            errors.add("Distilling vacuum recipes run on heat, not cold.");
        if (isCold() && (ultra() || requiredHeat != HeatCondition.NONE))
            errors.add("Distilling needs heat or cold, never both.");
        List<Integer> levels = params.levels;
        if (!levels.isEmpty()) {
            if (levels.size() != fluidResults.size())
                errors.add("Distilling has " + levels.size() + " levels for " + fluidResults.size() + " fluid results.");
            int previous = 0;
            for (int level : levels) {
                if (level < 1 || level > MAX_LEVELS)
                    errors.add("Distilling level " + level + " is not in 1 to " + MAX_LEVELS + ".");
                if (level <= previous)
                    errors.add("Distilling levels must be strictly increasing, but " + level + " follows " + previous + ".");
                previous = level;
            }
        }
        List<Integer> itemLevels = params.itemLevels;
        if (!itemLevels.isEmpty()) {
            if (itemLevels.size() != results.size())
                errors.add("Distilling has " + itemLevels.size() + " item_levels for " + results.size() + " item results.");
            for (int level : itemLevels)
                if (level < 0 || level > MAX_LEVELS)
                    errors.add("Distilling item level " + level + " is not in 0 to " + MAX_LEVELS + ".");
        }
        return errors;
    }

    @Override
    protected int getMaxInputCount() {
        return 0;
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
        return MAX_LEVELS;
    }

    @Override
    protected boolean canRequireHeat() {
        return true;
    }

    @Override
    protected boolean canSpecifyDuration() {
        return true;
    }

    /** Create's serializer with our params (the level lists and the {@code ultra} flag ride along in the JSON and the packet). */
    public static class Serializer implements RecipeSerializer<DistillingRecipe> {

        private final MapCodec<DistillingRecipe> codec = ProcessingRecipe.codec(DistillingRecipe::new, DistillingParams.CODEC);
        private final StreamCodec<RegistryFriendlyByteBuf, DistillingRecipe> streamCodec =
            ProcessingRecipe.streamCodec(DistillingRecipe::new, DistillingParams.STREAM_CODEC);

        @Override
        public MapCodec<DistillingRecipe> codec() {
            return codec;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, DistillingRecipe> streamCodec() {
            return streamCodec;
        }
    }
}
