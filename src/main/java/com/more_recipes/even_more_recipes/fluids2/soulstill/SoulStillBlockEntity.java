package com.more_recipes.even_more_recipes.fluids2.soulstill;

import com.more_recipes.even_more_recipes.fluids2.brewing.KettleBlockEntity;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Soul Still (recipe type {@code createevenmorerecipes:soul_distilling}): a heated, non-kinetic Kettle. A burner
 * below heats it; it runs at the 64 RPM reference speed on its own (20 s a recipe), the Compressed one 4x faster.
 */
public class SoulStillBlockEntity extends KettleBlockEntity {

    public static final int DEFAULT_TIME = 400;

    public SoulStillBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state, compressed, 4, 4);
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return SoulStilling.SOUL_DISTILLING;
    }

    @Override
    protected boolean needsRotation() {
        return false;
    }

    @Override
    protected int defaultTime() {
        return DEFAULT_TIME;
    }
}
