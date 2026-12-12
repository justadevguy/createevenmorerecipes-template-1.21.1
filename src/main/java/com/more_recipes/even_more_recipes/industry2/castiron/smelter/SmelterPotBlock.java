package com.more_recipes.even_more_recipes.industry2.castiron.smelter;

import com.more_recipes.even_more_recipes.industry.crucible.CrucibleBlock;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** The Smelter Pot's block: the Steel Crucible's behaviour with its own block entity type. */
public class SmelterPotBlock extends CrucibleBlock {

    public SmelterPotBlock(Properties properties) {
        super(properties, false);
    }

    @Override
    public BlockEntityType<? extends SmelterPotBlockEntity> getBlockEntityType() {
        return SmelterPots.SMELTER_POT_BE.get();
    }
}
