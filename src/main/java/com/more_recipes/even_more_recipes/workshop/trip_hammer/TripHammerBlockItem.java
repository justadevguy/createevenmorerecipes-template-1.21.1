package com.more_recipes.even_more_recipes.workshop.trip_hammer;

import com.simibubi.create.content.processing.AssemblyOperatorBlockItem;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Trip Hammer item: clicking the top of a Trip Anvil, or of a belt segment with one built in, places the hammer
 * two blocks above (as Create's press item does on depots and belts).
 */
public class TripHammerBlockItem extends AssemblyOperatorBlockItem {

    public TripHammerBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    protected boolean operatesOn(LevelReader level, BlockPos pos, BlockState placedOnState) {
        if (placedOnState.is(TripHammers.TRIP_ANVIL.get()))
            return true;
        return TripAnvils.hasAnvil(level.getBlockEntity(pos));
    }
}
