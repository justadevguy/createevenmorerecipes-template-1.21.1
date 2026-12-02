package com.more_recipes.even_more_recipes.compressed_packager;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.content.logistics.packager.PackagerBlock;
import com.simibubi.create.content.logistics.packager.PackagerBlockEntity;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** Create's packager with its own block entity type; a Packager Drive next to it speeds it up. */
public class CompressedPackagerBlock extends PackagerBlock {

    public CompressedPackagerBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntityType<? extends PackagerBlockEntity> getBlockEntityType() {
        return CreateEvenMoreRecipes.COMPRESSED_PACKAGER_BE.get();
    }
}
