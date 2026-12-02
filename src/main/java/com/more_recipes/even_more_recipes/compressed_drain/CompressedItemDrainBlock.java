package com.more_recipes.even_more_recipes.compressed_drain;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.content.fluids.drain.ItemDrainBlock;
import com.simibubi.create.content.fluids.drain.ItemDrainBlockEntity;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** Create's item drain with its own block entity type (see {@link CompressedItemDrainBlockEntity}). */
public class CompressedItemDrainBlock extends ItemDrainBlock {

    public CompressedItemDrainBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntityType<? extends ItemDrainBlockEntity> getBlockEntityType() {
        return CreateEvenMoreRecipes.COMPRESSED_ITEM_DRAIN_BE.get();
    }
}
