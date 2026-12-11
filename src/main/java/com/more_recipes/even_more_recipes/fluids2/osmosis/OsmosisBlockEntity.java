package com.more_recipes.even_more_recipes.fluids2.osmosis;

import com.more_recipes.even_more_recipes.fluids2.agro.AgroRecipe;
import com.more_recipes.even_more_recipes.fluids2.brewing.BrewingRecipe;
import com.more_recipes.even_more_recipes.fluids2.brewing.KettleBlockEntity;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Reverse Osmosis Unit (recipe type {@code createevenmorerecipes:osmosis}): a Kettle without a burner and with two
 * output tanks (Water and Brine). A Membrane in an input slot is needed for the seawater recipes and wears 1 durability
 * per 8 mB of input fluid ({@link AgroRecipe#consumeWearing}). 16 RPM minimum, 16 SU per RPM, 20 s at 64 RPM; the
 * Compressed one is 4x faster.
 */
public class OsmosisBlockEntity extends KettleBlockEntity {

    public static final int DEFAULT_TIME = 400;

    public OsmosisBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state, compressed, 2, 4);
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return Osmosis.OSMOSIS;
    }

    @Override
    protected boolean usesHeat() {
        return false;
    }

    @Override
    protected int outputTankCount() {
        return 2;
    }

    @Override
    protected int defaultTime() {
        return DEFAULT_TIME;
    }

    @Override
    protected void consume(BrewingRecipe recipe) {
        AgroRecipe.consumeWearing(this, recipe);
    }
}
