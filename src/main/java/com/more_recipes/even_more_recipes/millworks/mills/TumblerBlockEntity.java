package com.more_recipes.even_more_recipes.millworks.mills;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.content.kinetics.fan.processing.SplashingRecipe;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/**
 * The Tumbler: a drum that runs Create's sandpaper polishing recipes and, with at least {@value #WATER_PER_RUN} mB of
 * water in its tank, Create's splashing recipes too (using {@value #WATER_PER_RUN} mB per run). Every run takes
 * {@value #TIME} ticks at 16 RPM (those recipes have no time of their own); up to 16 runs per cycle.
 */
public class TumblerBlockEntity extends WorkshopMachineBlockEntity<StandardProcessingRecipe<SingleRecipeInput>> {

    /** Stress per RPM. */
    public static final double STRESS_IMPACT = 6;
    public static final int WATER_PER_RUN = 100;
    public static final int TIME = 60;
    public static final int MAX_RUNS = 16;
    public static final int TANK = 2000;
    public static final MachineLayout LAYOUT = MachineLayout.items(2, 6).withInputTank(TANK).withMaxRuns(MAX_RUNS);

    public TumblerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, false, LAYOUT);
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return AllRecipeTypes.SANDPAPER_POLISHING;
    }

    @Override
    public List<RecipeType<?>> productionRecipeTypes() {
        return List.of(AllRecipeTypes.SANDPAPER_POLISHING.getType(), AllRecipeTypes.SPLASHING.getType());
    }

    /** Polishing recipes, then splashing recipes (those only run while there is water: see {@link #matches}). */
    @Override
    protected List<RecipeHolder<StandardProcessingRecipe<SingleRecipeInput>>> recipes() {
        List<RecipeHolder<StandardProcessingRecipe<SingleRecipeInput>>> all = new ArrayList<>();
        addAll(all, AllRecipeTypes.SANDPAPER_POLISHING);
        addAll(all, AllRecipeTypes.SPLASHING);
        return all;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private void addAll(List<RecipeHolder<StandardProcessingRecipe<SingleRecipeInput>>> out, AllRecipeTypes type) {
        RecipeType<Recipe<SingleRecipeInput>> recipeType = type.<SingleRecipeInput, Recipe<SingleRecipeInput>>getType();
        for (RecipeHolder holder : level.getRecipeManager().getAllRecipesFor(recipeType))
            out.add(holder);
    }

    private boolean hasWater() {
        return inputTank != null && inputTank.getFluid().is(Fluids.WATER) && inputTank.getFluidAmount() >= WATER_PER_RUN;
    }

    @Override
    protected boolean matches(StandardProcessingRecipe<SingleRecipeInput> recipe) {
        if (recipe instanceof SplashingRecipe && !hasWater())
            return false;
        return super.matches(recipe);
    }

    @Override
    protected List<ItemStack> consume(StandardProcessingRecipe<SingleRecipeInput> recipe) {
        List<ItemStack> remainders = super.consume(recipe);
        if (recipe instanceof SplashingRecipe && inputTank != null)
            inputTank.drain(WATER_PER_RUN, IFluidHandler.FluidAction.EXECUTE);
        return remainders;
    }

    @Override
    protected int processingTime(StandardProcessingRecipe<SingleRecipeInput> recipe) {
        return TIME;
    }

    @Override
    protected boolean acceptsFluid(FluidStack stack) {
        return stack.is(Fluids.WATER);
    }
}
