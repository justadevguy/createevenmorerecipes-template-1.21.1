package com.more_recipes.even_more_recipes.bulk_processing;

import java.util.List;
import java.util.function.Supplier;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.content.kinetics.fan.processing.FanProcessingType;
import com.simibubi.create.foundation.recipe.RecipeApplier;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A fan processing type with its own recipe type that hands anything without a recipe of that type to a
 * fallback type (Fluxing to Melting, Melting to Create's Blasting). The burner states that trigger these
 * types used to trigger Blasting, so with the fallback existing setups keep working.
 */
public abstract class BulkFanType implements FanProcessingType {

    private final BulkRecipeTypes recipeType;
    private final TagKey<Block> catalysts;
    private final Supplier<? extends FanProcessingType> fallback;

    protected BulkFanType(BulkRecipeTypes recipeType, String catalystTag, Supplier<? extends FanProcessingType> fallback) {
        this.recipeType = recipeType;
        this.catalysts = BlockTags.create(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, catalystTag));
        this.fallback = fallback;
    }

    /** Extra condition on a catalyst block's state, such as its heat level. */
    protected abstract boolean isHotEnough(BlockState state);

    @Override
    public boolean isValidAt(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.is(catalysts) && isHotEnough(state);
    }

    @Override
    public boolean canProcess(ItemStack stack, Level level) {
        return recipeType.find(stack, level).isPresent() || fallback.get().canProcess(stack, level);
    }

    @Override
    @Nullable
    public List<ItemStack> process(ItemStack stack, Level level) {
        return recipeType.find(stack, level)
            .map(recipe -> RecipeApplier.applyRecipeOn(level, stack, recipe.value(), true))
            .orElseGet(() -> fallback.get().process(stack, level));
    }
}
