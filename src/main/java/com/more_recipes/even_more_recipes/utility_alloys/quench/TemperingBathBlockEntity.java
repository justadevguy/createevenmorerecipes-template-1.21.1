package com.more_recipes.even_more_recipes.utility_alloys.quench;

import com.more_recipes.even_more_recipes.utility_alloys.AlloyProcessorBlockEntity;
import com.more_recipes.even_more_recipes.utility_alloys.UtilityAlloys;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Block entity for Tempering Bath and Compressed Tempering Bath.
 */
public class TemperingBathBlockEntity extends AlloyProcessorBlockEntity<TemperingRecipe> {

    public static final float BASE_STRESS = 4f;
    public static final float COMPRESSED_STRESS = 32f;

    public TemperingBathBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state, compressed, compressed ? 4 : 2);
    }

    @Override
    protected RecipeType<TemperingRecipe> recipeType() {
        return UtilityAlloys.TEMPERING.<SingleRecipeInput, TemperingRecipe>getType();
    }

    @Override
    protected String statusKey() {
        return "tempering_bath";
    }
}
