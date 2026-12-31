package com.more_recipes.even_more_recipes.trolley;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** A Bronze, Steel or Titanium Loading Station: the plain station's rules with its tier's interval and stacks per round. */
public class TierStationBlockEntity extends LoadingStationBlockEntity {

    public TierStationBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    private StationTier tier() {
        return ((TierStationBlock) getBlockState().getBlock()).tier();
    }

    @Override
    protected int interval() {
        return tier().interval();
    }

    @Override
    protected int stacksPerRound() {
        return tier().stacks();
    }
}
