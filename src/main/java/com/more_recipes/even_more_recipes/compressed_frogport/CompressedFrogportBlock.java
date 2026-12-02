package com.more_recipes.even_more_recipes.compressed_frogport;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.content.logistics.packagePort.frogport.FrogportBlock;
import com.simibubi.create.content.logistics.packagePort.frogport.FrogportBlockEntity;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** Create's frogport with its own block entity type (reach: {@link CompressedFrogport#RANGE}). */
public class CompressedFrogportBlock extends FrogportBlock {

    public CompressedFrogportBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntityType<? extends FrogportBlockEntity> getBlockEntityType() {
        return CreateEvenMoreRecipes.COMPRESSED_FROGPORT_BE.get();
    }
}
