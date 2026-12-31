package com.more_recipes.even_more_recipes.supercompressed;

import com.more_recipes.even_more_recipes.compressed_drain.CompressedItemDrainBlock;
import com.simibubi.create.content.fluids.drain.ItemDrainBlockEntity;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** The Compressed Item Drain's upgrade: its own block entity type (see {@link SupercompressedItemDrainBlockEntity}). */
public class SupercompressedItemDrainBlock extends CompressedItemDrainBlock {

    public SupercompressedItemDrainBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntityType<? extends ItemDrainBlockEntity> getBlockEntityType() {
        return Supercompressed.ITEM_DRAIN_BE.get();
    }
}
