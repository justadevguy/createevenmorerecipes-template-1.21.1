package com.more_recipes.even_more_recipes.oilworks.offshore;

import com.more_recipes.even_more_recipes.fluids.crude.WellheadBlock;
import com.more_recipes.even_more_recipes.fluids.crude.WellheadBlockEntity;
import com.more_recipes.even_more_recipes.oilworks.sources.OilSources;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** The Offshore Wellhead: a Wellhead that stands on a Platform Deck; a Pumpjack goes on top as usual. See the block entity. */
public class OffshoreWellheadBlock extends WellheadBlock {

    public OffshoreWellheadBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntityType<? extends WellheadBlockEntity> getBlockEntityType() {
        return OilSources.OFFSHORE_WELLHEAD.type().get();
    }
}
