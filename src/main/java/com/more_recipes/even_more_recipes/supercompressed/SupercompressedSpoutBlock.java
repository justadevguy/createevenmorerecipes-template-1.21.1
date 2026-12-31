package com.more_recipes.even_more_recipes.supercompressed;

import com.more_recipes.even_more_recipes.compressed_spout.CompressedSpoutBlock;
import com.simibubi.create.content.fluids.spout.SpoutBlockEntity;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** The Compressed Spout's upgrade: its own block entity type (see {@link SupercompressedSpoutBlockEntity}). */
public class SupercompressedSpoutBlock extends CompressedSpoutBlock {

    public SupercompressedSpoutBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntityType<? extends SpoutBlockEntity> getBlockEntityType() {
        return Supercompressed.SPOUT_BE.get();
    }
}
