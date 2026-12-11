package com.more_recipes.even_more_recipes.ironworks.hammer;

import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.trip_hammer.HammeringRecipe;
import com.more_recipes.even_more_recipes.workshop.trip_hammer.TripHammers;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class CastIronTripHammerBlockEntity extends WorkshopMachineBlockEntity<HammeringRecipe> {

    public static final MachineLayout LAYOUT = MachineLayout.items(1, 4).withMinRpm(16);
    public static final float SPEED_MULTIPLIER = 2.0f;

    public CastIronTripHammerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state, compressed, LAYOUT);
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return TripHammers.HAMMERING;
    }

    @Override
    protected float speedMultiplier() {
        return SPEED_MULTIPLIER;
    }
}
