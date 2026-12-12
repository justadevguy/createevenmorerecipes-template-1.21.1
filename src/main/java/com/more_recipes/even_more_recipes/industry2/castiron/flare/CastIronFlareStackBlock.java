package com.more_recipes.even_more_recipes.industry2.castiron.flare;

import com.more_recipes.even_more_recipes.industry.flare.FlareStackBlock;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** The Cast Iron Flare Stack's block: the Flare Stack with its own block entity type. */
public class CastIronFlareStackBlock extends FlareStackBlock {

    public CastIronFlareStackBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntityType<? extends CastIronFlareStackBlockEntity> getBlockEntityType() {
        return CastIronFlares.FLARE_STACK_BE.get();
    }
}
