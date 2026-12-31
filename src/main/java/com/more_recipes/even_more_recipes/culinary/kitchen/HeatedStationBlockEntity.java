package com.more_recipes.even_more_recipes.culinary.kitchen;

import java.util.List;

import com.more_recipes.even_more_recipes.millworks.kitchen.HeatedKitchenBlockEntity;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The kitchen machines that cook (Brick Oven, Deep Fryer, and Culinary II's BBQ Smoker, Wok, Soup Pot, Griddle, Tandoor Oven and Steamer): a heated kitchen machine (the heat is read from the block at the
 * back or above, with Create's Basin rule; a recipe whose {@code heat_requirement} is missing makes no progress and consumes
 * nothing). Smoke over the oven, bubbles over the fryer while it runs.
 */
public class HeatedStationBlockEntity extends HeatedKitchenBlockEntity<StandardProcessingRecipe<SingleRecipeInput>> {

    private final Station station;

    public HeatedStationBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, Station station) {
        this(type, pos, state, station, false);
    }

    /** {@code compressed}: a Compressed twin (chat 5); a Supercompressed block builds this too and the tier is read from the block. */
    public HeatedStationBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, Station station, boolean compressed) {
        super(type, pos, state, compressed ? station.layout.compressed() : station.layout, compressed);
        this.station = station;
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return station.recipeType();
    }

    @Override
    protected List<RecipeHolder<StandardProcessingRecipe<SingleRecipeInput>>> recipes() {
        return Station.mostSpecificFirst(super.recipes());
    }

    @Override
    protected void clientTick() {
        if (station == Station.BRICK_OVEN || station == Station.BBQ_SMOKER || station == Station.TANDOOR_OVEN)
            puff(ParticleTypes.CAMPFIRE_COSY_SMOKE, 12, 0.9);
        else if (station == Station.GRIDDLE || station == Station.WAFFLE_IRON || station == Station.CREPE_GRIDDLE)
            puff(ParticleTypes.SMOKE, 16, 0.75);
        else if (station == Station.STEAMER)
            puff(ParticleTypes.CLOUD, 6, 0.9);
        else
            puff(ParticleTypes.BUBBLE_POP, 5, 0.75);
    }
}
