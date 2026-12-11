package com.more_recipes.even_more_recipes.fluids2.hydrolyzer;

import com.more_recipes.even_more_recipes.fluids2.brewing.KettleBlockEntity;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Hydrolyzer (recipe type {@code createevenmorerecipes:hydrolyzing}): a heated Kettle that breaks starch and cellulose
 * into Glucose Solution with an Enzyme Solution and water, leaving Biochar. 16 RPM minimum, 8 SU per RPM, 30 s at 64 RPM.
 */
public class HydrolyzerBlockEntity extends KettleBlockEntity {

    public static final int DEFAULT_TIME = 600;

    public HydrolyzerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, false, 4, 2);
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return Hydrolysis.HYDROLYZING;
    }

    @Override
    protected int defaultTime() {
        return DEFAULT_TIME;
    }
}
