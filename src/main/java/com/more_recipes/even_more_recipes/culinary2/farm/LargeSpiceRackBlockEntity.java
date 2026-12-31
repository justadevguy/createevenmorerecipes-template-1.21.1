package com.more_recipes.even_more_recipes.culinary2.farm;

import com.more_recipes.even_more_recipes.culinary.spices.SpiceRackBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** The Large Spice Rack's 18 slots (the Spice Rack's behaviour with a bigger inventory; spices, herbs and salt only). */
public class LargeSpiceRackBlockEntity extends SpiceRackBlockEntity {

    public static final int SLOTS = 18;

    public LargeSpiceRackBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, SLOTS);
    }
}
