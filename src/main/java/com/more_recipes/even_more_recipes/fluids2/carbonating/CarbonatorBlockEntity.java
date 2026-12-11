package com.more_recipes.even_more_recipes.fluids2.carbonating;

import com.more_recipes.even_more_recipes.fluids2.brewing.KettleBlockEntity;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Carbonator: a Brewing Kettle without a burner (recipe type {@code createevenmorerecipes:carbonating}): a liquid and
 * a gas (Carbon Dioxide) in the two input tanks, one item slot (Salt), a fluid out. Machine tanks are pressure-rated.
 * Recipes are 10 s at 64 RPM unless they say otherwise; 8 SU per RPM.
 */
public class CarbonatorBlockEntity extends KettleBlockEntity {

    /** Length of a recipe that gives no {@code processing_time}: 10 s at 64 RPM. */
    public static final int DEFAULT_TIME = 200;

    public CarbonatorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, false, 1, 0);
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return Carbonating.CARBONATING;
    }

    @Override
    protected boolean usesHeat() {
        return false;
    }

    @Override
    protected int defaultTime() {
        return DEFAULT_TIME;
    }
}
