package com.more_recipes.even_more_recipes.trolley.kit;

import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.trolley.LoadingStationBlockEntity;
import com.more_recipes.even_more_recipes.trolley.StationTier;
import com.more_recipes.even_more_recipes.trolley.TierStationBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;

/** A Loading Station of its own speed: a line of kind "station" in tools/tables/trolleys_table.py. */
public class KitStationBlock extends TierStationBlock {

    private final Supplier<? extends BlockEntityType<? extends LoadingStationBlockEntity>> type;

    public KitStationBlock(Properties properties, StationTier tier,
                           Supplier<? extends BlockEntityType<? extends LoadingStationBlockEntity>> type) {
        super(properties, tier);
        this.type = type;
    }

    @Override
    public BlockEntityType<? extends LoadingStationBlockEntity> getBlockEntityType() {
        return type.get();
    }
}
