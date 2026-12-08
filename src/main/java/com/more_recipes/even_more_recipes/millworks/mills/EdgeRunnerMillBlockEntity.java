package com.more_recipes.even_more_recipes.millworks.mills;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Edge Runner Mill: runs Create's milling recipes, then its crushing recipes, with exactly their results and chances
 * (no yield bonus: the ore line's 10x cap is untouched), 1.5x as slowly as the recipe says, up to 8 runs per cycle.
 * Needs 16 RPM. The Create recipes take a plain {@code RecipeInput}; the machine base only ever reads their ingredients
 * and results, so the holders are handed over typed for it.
 */
public class EdgeRunnerMillBlockEntity extends WorkshopMachineBlockEntity<StandardProcessingRecipe<SingleRecipeInput>> {

    /** Stress per RPM. */
    public static final double STRESS_IMPACT = 12;
    /** A recipe's time is multiplied by this. */
    public static final float TIME_FACTOR = 1.5f;
    public static final int MAX_RUNS = 8;
    public static final int MIN_RPM = 16;
    public static final MachineLayout LAYOUT = MachineLayout.items(2, 9).withMaxRuns(MAX_RUNS).withMinRpm(MIN_RPM);

    public EdgeRunnerMillBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, false, LAYOUT);
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return AllRecipeTypes.MILLING;
    }

    @Override
    public List<RecipeType<?>> productionRecipeTypes() {
        return List.of(AllRecipeTypes.MILLING.getType(), AllRecipeTypes.CRUSHING.getType());
    }

    /** Milling recipes first, then crushing recipes. */
    @Override
    protected List<RecipeHolder<StandardProcessingRecipe<SingleRecipeInput>>> recipes() {
        List<RecipeHolder<StandardProcessingRecipe<SingleRecipeInput>>> all = new ArrayList<>();
        addAll(all, AllRecipeTypes.MILLING);
        addAll(all, AllRecipeTypes.CRUSHING);
        return all;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private void addAll(List<RecipeHolder<StandardProcessingRecipe<SingleRecipeInput>>> out, AllRecipeTypes type) {
        RecipeType<Recipe<RecipeInput>> recipeType = type.<RecipeInput, Recipe<RecipeInput>>getType();
        for (RecipeHolder holder : level.getRecipeManager().getAllRecipesFor(recipeType))
            out.add(holder);
    }

    @Override
    protected int processingTime(StandardProcessingRecipe<SingleRecipeInput> recipe) {
        return Math.round(super.processingTime(recipe) * TIME_FACTOR);
    }
}
