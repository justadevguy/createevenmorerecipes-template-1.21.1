package com.more_recipes.even_more_recipes.ironworks.rolling;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Block entity for the Rolling Mill and Compressed Rolling Mill.
 */
public class RollingMillBlockEntity extends WorkshopMachineBlockEntity<RollingRecipe> {

    public RollingMillBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state, compressed, compressed ? RollingMills.COMPRESSED_LAYOUT : RollingMills.LAYOUT);
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return RollingMills.ROLLING;
    }
}
