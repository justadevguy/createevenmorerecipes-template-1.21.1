package com.more_recipes.even_more_recipes.ruins;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** The lever of a Gauntlet Arena: a war drum in another shape, with waves that pay every fighter. */
public class GauntletLeverBlock extends WarDrumBlock {
    public GauntletLeverBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntityType<? extends WarDrumBlockEntity> getBlockEntityType() {
        return Ruins.GAUNTLET_LEVER.type();
    }
}
