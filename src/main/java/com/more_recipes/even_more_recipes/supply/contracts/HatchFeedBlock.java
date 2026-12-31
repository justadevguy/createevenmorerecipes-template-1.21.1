package com.more_recipes.even_more_recipes.supply.contracts;

import com.more_recipes.even_more_recipes.trolley.AddressedStationBlock;
import com.more_recipes.even_more_recipes.trolley.LoadingStationBlockEntity;
import com.more_recipes.even_more_recipes.trolley.StationMode;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class HatchFeedBlock extends AddressedStationBlock {
    public HatchFeedBlock(Properties properties) {
        super(properties, false);
        registerDefaultState(defaultBlockState().setValue(MODE, StationMode.UNLOAD));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return super.getStateForPlacement(context).setValue(MODE, StationMode.UNLOAD);
    }

    @Override
    public BlockEntityType<? extends LoadingStationBlockEntity> getBlockEntityType() {
        return Contracts.HATCH_FEED.type();
    }
}
