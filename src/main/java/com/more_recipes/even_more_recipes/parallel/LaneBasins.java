package com.more_recipes.even_more_recipes.parallel;

import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

import javax.annotation.Nullable;

import com.more_recipes.even_more_recipes.parallel.routing.BasinPacking;
import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import com.simibubi.create.content.processing.basin.BasinRecipe;
import com.simibubi.create.content.processing.recipe.ProcessingRecipe;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * The three basins under a row machine (Parallel Press compacting, Parallel Mixer), each with its own recipe.
 * <p>
 * The machine overrides {@code getBasin()} to return {@link #activeBasin()}, so Create's own
 * {@code getMatchingRecipes} / {@code matchBasinRecipe} work on whichever lane is {@link #active}. Heat, filters and
 * outputs are each basin's own, through {@link BasinRecipe}.
 */
public final class LaneBasins {

    public static final int LANES = ParallelRow.LANES.length;
    public static final int MIDDLE = 1;

    private final BlockEntity owner;
    /** A Routed machine's packing of lane results, or null. */
    @Nullable
    private final BasinPacking packing;
    /** Index into {@link ParallelRow#LANES} that {@link #activeBasin()} returns. */
    public int active = MIDDLE;
    private final Recipe<?>[] recipes = new Recipe<?>[LANES];

    public LaneBasins(BlockEntity owner) {
        this(owner, null);
    }

    public LaneBasins(BlockEntity owner, @Nullable BasinPacking packing) {
        this.owner = owner;
        this.packing = packing;
    }

    /** Create's {@link BasinRecipe#apply}, with the lane's results packed if a Routed machine is packing them. */
    private boolean apply(int lane, BasinBlockEntity basin, Recipe<?> recipe) {
        if (packing == null)
            return BasinRecipe.apply(basin, recipe);
        return packing.applying(lane, basin, () -> BasinRecipe.apply(basin, recipe));
    }

    public Optional<BasinBlockEntity> basin(int lane) {
        if (owner.getLevel() == null)
            return Optional.empty();
        Direction.Axis axis = ParallelRow.axisOf(owner.getBlockState());
        if (axis == null)
            return Optional.empty();
        BlockPos pos = ParallelRow.lane(owner.getBlockPos(), axis, ParallelRow.LANES[lane]).below(2);
        return owner.getLevel().getBlockEntity(pos) instanceof BasinBlockEntity basin ? Optional.of(basin) : Optional.empty();
    }

    public Optional<BasinBlockEntity> activeBasin() {
        return basin(active);
    }

    /**
     * Picks each lane's recipe (none for a basin that is blocked or matches nothing) with {@code matching}, the
     * machine's {@code getMatchingRecipes}. Leaves the middle lane active. Returns whether any lane can run.
     */
    public boolean refresh(Supplier<List<Recipe<?>>> matching) {
        boolean any = false;
        for (int lane = 0; lane < LANES; lane++) {
            active = lane;
            recipes[lane] = null;
            if (activeBasin().filter(BasinBlockEntity::canContinueProcessing).isEmpty())
                continue;
            List<Recipe<?>> found = matching.get();
            if (!found.isEmpty()) {
                recipes[lane] = found.getFirst();
                any = true;
            }
        }
        active = MIDDLE;
        return any;
    }

    /** One of the chosen recipes (the first non-empty lane), for Create code that reads {@code currentRecipe}. */
    @Nullable
    public Recipe<?> representative() {
        for (Recipe<?> recipe : recipes)
            if (recipe != null)
                return recipe;
        return null;
    }

    /** The chosen recipe with the longest processing time, so a shared stroke is long enough for every lane. */
    @Nullable
    public Recipe<?> slowest() {
        Recipe<?> slowest = null;
        int longest = -1;
        for (Recipe<?> recipe : recipes) {
            if (recipe == null)
                continue;
            int duration = recipe instanceof ProcessingRecipe<?, ?> p ? p.getProcessingDuration() : 0;
            if (duration > longest) {
                longest = duration;
                slowest = recipe;
            }
        }
        return slowest;
    }

    @Nullable
    public Recipe<?> recipe(int lane) {
        return recipes[lane];
    }

    /** Runs each lane's recipe once in its basin. */
    public void applyAll() {
        applyAll(1);
    }

    /**
     * Runs each lane's recipe up to {@code batches} times in its basin. Create's {@link BasinRecipe#apply} checks heat,
     * ingredients and room for the outputs itself, so a lane stops as soon as one batch fails.
     */
    public void applyAll(int batches) {
        for (int lane = 0; lane < LANES; lane++) {
            Recipe<?> recipe = recipes[lane];
            if (recipe == null)
                continue;
            int l = lane;
            basin(lane).ifPresent(basin -> {
                boolean applied = false;
                for (int i = 0; i < batches && apply(l, basin, recipe); i++)
                    applied = true;
                if (applied)
                    basin.inputTank.sendDataImmediately();
                basin.notifyChangeOfContents();
            });
        }
    }
}
