package com.more_recipes.even_more_recipes.thermal;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.mixin.BasinOperatingBlockEntityInvoker;
import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import com.simibubi.create.content.processing.basin.BasinOperatingBlockEntity;
import com.simibubi.create.content.processing.basin.BasinRecipe;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.content.processing.recipe.HeatCondition;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.Level;

/**
 * Which heat the basin above a heater is waiting for. Create's recipe matching ({@code BasinRecipe.apply}) drops
 * every recipe the heat below can't serve yet, so asking the operator for its matching recipes would never find
 * the recipe that needs more heat. While {@link #probe} runs, {@code BasinRecipeHeatProbeMixin} makes the basin
 * report Superheated, so every recipe whose ingredients are there matches, and the heat the first one needs (the
 * one Create would start, see {@link #probe}) is the demand. Used by the Burner Controller and the Lava Heater.
 */
public final class HeatDemand {
    /** The thread running a probe, or null. Per thread, so the integrated server and the client never mix. */
    private static volatile @Nullable Thread probing;

    private HeatDemand() {}

    /** True while a probe runs on this thread: the basin's heat then reads as Superheated. */
    public static boolean isProbing() {
        return probing == Thread.currentThread();
    }

    /**
     * The heat the recipe the basin above {@code heaterPos} would start needs (the one with the most ingredients,
     * as Create picks it), ignoring the heat that is there now. {@link HeatCondition#NONE} when there is no basin with an operator, the basin is empty, or no
     * recipe matches. Server side only.
     */
    public static HeatCondition required(Level level, BlockPos heaterPos) {
        if (level.isClientSide)
            return HeatCondition.NONE;
        BlockPos basinPos = heaterPos.above();
        // Pyro chat 6: a Heat Conduit on the heater carries the demand of the work on the Heat Vent at the line's end.
        if (com.more_recipes.even_more_recipes.pyro.heat.HeatConduits.isConduit(level.getBlockState(basinPos)))
            return com.more_recipes.even_more_recipes.pyro.heat.HeatConduits.demandThrough(level, heaterPos);
        if (!(level.getBlockEntity(basinPos) instanceof BasinBlockEntity basin) || basin.isEmpty())
            return HeatCondition.NONE;
        if (!(level.getBlockEntity(basinPos.above(2)) instanceof BasinOperatingBlockEntity operator))
            return HeatCondition.NONE;
        return probe(operator);
    }

    private static HeatCondition probe(BasinOperatingBlockEntity operator) {
        Thread previous = probing;
        probing = Thread.currentThread();
        List<Recipe<?>> recipes;
        try {
            recipes = ((BasinOperatingBlockEntityInvoker) operator).createevenmorerecipes$getMatchingRecipes();
        } finally {
            probing = previous;
        }
        // Create starts the matching recipe with the most ingredients (it sorts the list that way), so the first one
        // is what would run if the heat were enough. Taking the highest requirement of all matches instead would
        // wrongly ask for Superheated whenever an ingot sits in the basin, because every metal's remelt recipe
        // (one ingot, Superheated) matches next to the recipe that really runs (iron + copper -> bronze, Heated).
        if (recipes.isEmpty() || !(recipes.get(0) instanceof BasinRecipe first))
            return HeatCondition.NONE;
        return first.getRequiredHeat();
    }

    /** True if {@code heat} already serves {@code condition}. */
    public static boolean satisfied(HeatCondition condition, HeatLevel heat) {
        return condition.testBlazeBurner(heat);
    }
}
