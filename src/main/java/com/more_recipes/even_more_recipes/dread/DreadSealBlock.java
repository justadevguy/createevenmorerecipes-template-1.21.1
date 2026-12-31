package com.more_recipes.even_more_recipes.dread;

import com.more_recipes.even_more_recipes.ruins.WarDrumBlock;
import com.more_recipes.even_more_recipes.ruins.WarDrumBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

/** The seal a Spire boss waits under: strike it to call them. */
public class DreadSealBlock extends WarDrumBlock {
    public DreadSealBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntityType<? extends WarDrumBlockEntity> getBlockEntityType() {
        return DreadSpire.SEAL.type();
    }
}
