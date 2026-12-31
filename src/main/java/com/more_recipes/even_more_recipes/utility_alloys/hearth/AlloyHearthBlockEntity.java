package com.more_recipes.even_more_recipes.utility_alloys.hearth;

import com.more_recipes.even_more_recipes.utility_alloys.AlloyProcessorBlockEntity;
import com.more_recipes.even_more_recipes.utility_alloys.UtilityAlloys;
import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Block entity for Alloy Hearth and Compressed Alloy Hearth: heated from below.
 */
public class AlloyHearthBlockEntity extends AlloyProcessorBlockEntity<AlloyingRecipe> {

    public static final float BASE_STRESS = 8f;
    public static final float COMPRESSED_STRESS = 64f;

    public AlloyHearthBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state, compressed, compressed ? 8 : 4);
    }

    @Override
    protected RecipeType<AlloyingRecipe> recipeType() {
        return UtilityAlloys.ALLOYING.<SingleRecipeInput, AlloyingRecipe>getType();
    }

    @Override
    protected String statusKey() {
        return "alloy_hearth";
    }

    @Override
    protected boolean hasRequiredHeat(AlloyingRecipe recipe) {
        HeatLevel heat = BasinBlockEntity.getHeatLevelOf(level.getBlockState(worldPosition.below()));
        return recipe.getRequiredHeat().testBlazeBurner(heat);
    }
}
