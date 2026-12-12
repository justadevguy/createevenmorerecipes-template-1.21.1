package com.more_recipes.even_more_recipes.industry2.castiron.smelter;

import com.more_recipes.even_more_recipes.industry.crucible.CrucibleBlockEntity;
import com.more_recipes.even_more_recipes.industry.crucible.CrucibleSmeltingRecipe;
import com.simibubi.create.content.processing.recipe.HeatCondition;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A small Crucible: 2 input slots, a {@value #CAPACITY} mB tank, 4 output slots, {@value #SPEED}x the speed, and only
 * recipes that need no heat or Heated (never Superheated).
 */
public class SmelterPotBlockEntity extends CrucibleBlockEntity {

    public static final int CAPACITY = 2000;
    public static final int INPUTS = 2;
    public static final int OUTPUTS = 4;
    public static final float SPEED = 0.5f;

    public SmelterPotBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, false, INPUTS, OUTPUTS, CAPACITY);
    }

    @Override
    protected float baseSpeed() {
        return SPEED;
    }

    @Override
    protected boolean allows(CrucibleSmeltingRecipe recipe) {
        return recipe.heat() == HeatCondition.NONE || recipe.heat() == HeatCondition.HEATED;
    }
}
