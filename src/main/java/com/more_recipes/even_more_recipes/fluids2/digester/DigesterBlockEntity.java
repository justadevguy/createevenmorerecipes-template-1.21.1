package com.more_recipes.even_more_recipes.fluids2.digester;

import com.more_recipes.even_more_recipes.fluids2.brewing.KettleBlockEntity;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Sewage Digester (recipe type {@code createevenmorerecipes:digesting}): a heated Kettle with two output tanks (the
 * Biogas and the Digestate). 16 RPM minimum, 8 SU per RPM, 60 s at 64 RPM by default; the Compressed one is 4x faster.
 */
public class DigesterBlockEntity extends KettleBlockEntity {

    public static final int DEFAULT_TIME = 1200;

    public DigesterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state, compressed);
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return Digesting.DIGESTING;
    }

    @Override
    protected int outputTankCount() {
        return 2;
    }

    @Override
    protected int defaultTime() {
        return DEFAULT_TIME;
    }
}
