package com.more_recipes.even_more_recipes.fluids2.layup;

import com.more_recipes.even_more_recipes.fluids2.brewing.KettleBlockEntity;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Fiberglass Layup Table: a {@link KettleBlockEntity} without a burner that runs the {@code layup} recipes: a Glass
 * Fibre Mat in the input slot, Epoxy Resin and Epoxy Hardener from pipes -> Fiberglass Sheets in the output buffer.
 * One input slot, 4 output slots, 6 SU per RPM (see {@link Layup}), 15 s at 64 RPM.
 */
public class LayupTableBlockEntity extends KettleBlockEntity {

    public static final int DEFAULT_TIME = 300;

    public LayupTableBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, false, 1, 4);
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return Layup.LAYUP;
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
