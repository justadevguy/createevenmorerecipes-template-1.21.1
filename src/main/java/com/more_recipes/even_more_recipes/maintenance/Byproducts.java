package com.more_recipes.even_more_recipes.maintenance;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.content.processing.recipe.ProcessingRecipe;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Byproduct Recovery for Create's own machines (Millstone, Saw, Crushing Wheels), called from their mixins. */
public final class Byproducts {

    private Byproducts() {}

    /** Rolls {@code recipe} with {@code machine}'s Byproduct Recovery (never for a recipe with a metal output). */
    public static List<ItemStack> roll(ProcessingRecipe<?, ?> recipe, RandomSource random, @Nullable BlockEntity machine) {
        float factor = MachineBuffs.chanceFactor(machine);
        if (factor <= 1 || MachineBuffs.hasMetalOutput(recipe.getRollableResults()))
            return recipe.rollResults(random);
        return recipe.rollResults(MachineBuffs.boostChances(recipe.getRollableResults(), factor), random);
    }

    /** The crushing wheel next to a controller with the best Byproduct Recovery, or null. */
    public static @Nullable BlockEntity bestNeighbour(Level level, BlockPos pos) {
        BlockEntity best = null;
        float factor = 1;
        for (Direction direction : Direction.values()) {
            BlockEntity be = level.getBlockEntity(pos.relative(direction));
            float f = MachineBuffs.chanceFactor(be);
            if (f > factor) {
                factor = f;
                best = be;
            }
        }
        return best;
    }
}
