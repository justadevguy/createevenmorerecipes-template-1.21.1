package com.more_recipes.even_more_recipes.fluids2.pharmacy;

import com.more_recipes.even_more_recipes.fluids2.brewing.KettleBlockEntity;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Pharmacy Reactor: a Brewing Kettle without a burner (recipe type {@code createevenmorerecipes:compounding}): two
 * fluids and up to 4 items in, a fluid or items out. 16 RPM minimum, 8 SU per RPM, 15 s at 64 RPM by default. The
 * Compressed one is 4x faster with 16 bucket tanks and 8 output slots.
 */
public class PharmacyReactorBlockEntity extends KettleBlockEntity {

    public static final int DEFAULT_TIME = 300;

    public PharmacyReactorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state, compressed, 4, 4);
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return Pharmacy.COMPOUNDING;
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
