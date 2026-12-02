package com.more_recipes.even_more_recipes.compressed_spout;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.content.fluids.spout.SpoutBlock;
import com.simibubi.create.content.fluids.spout.SpoutBlockEntity;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** Create's spout with its own block entity type (see {@link CompressedSpoutBlockEntity}). */
public class CompressedSpoutBlock extends SpoutBlock {

    public CompressedSpoutBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntityType<? extends SpoutBlockEntity> getBlockEntityType() {
        return CreateEvenMoreRecipes.COMPRESSED_SPOUT_BE.get();
    }
}
