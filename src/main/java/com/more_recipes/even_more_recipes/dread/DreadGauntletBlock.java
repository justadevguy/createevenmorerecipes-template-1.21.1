package com.more_recipes.even_more_recipes.dread;

import com.more_recipes.even_more_recipes.ruins.WarDrumBlock;
import com.more_recipes.even_more_recipes.ruins.WarDrumBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

/** The endless Dread Gauntlet: use it to start. */
public class DreadGauntletBlock extends WarDrumBlock {
    public DreadGauntletBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntityType<? extends WarDrumBlockEntity> getBlockEntityType() {
        return DreadSpire.GAUNTLET.type();
    }
}
