package com.more_recipes.even_more_recipes.tacz.gunsmith;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** Compressed Mechanical Gunsmith: same block, its own block entity type. */
public class CompressedMechanicalGunsmithBlock extends MechanicalGunsmithBlock {

    public CompressedMechanicalGunsmithBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntityType<? extends MechanicalGunsmithBlockEntity> getBlockEntityType() {
        return CreateEvenMoreRecipes.COMPRESSED_MECHANICAL_GUNSMITH_BE.get();
    }
}
