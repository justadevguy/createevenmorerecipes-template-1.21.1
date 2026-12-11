package com.more_recipes.even_more_recipes.ironworks.ladle;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;

/**
 * Ladle item: places the {@link LadleBlock} in the world.
 */
public class LadleItem extends BlockItem {

    public LadleItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        return super.useOn(context);
    }
}
