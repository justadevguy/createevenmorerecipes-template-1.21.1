package com.more_recipes.even_more_recipes.compressed_kinetics.millstone;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.content.kinetics.millstone.MillstoneBlock;
import com.simibubi.create.content.kinetics.millstone.MillstoneBlockEntity;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** Create's millstone with its own block entity type (see {@link CompressedMillstoneBlockEntity}). */
public class CompressedMillstoneBlock extends MillstoneBlock {

    /** Stress per RPM compared to Create's millstone. */
    public static final double STRESS_MULTIPLIER = 8;

    public CompressedMillstoneBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntityType<? extends MillstoneBlockEntity> getBlockEntityType() {
        return CreateEvenMoreRecipes.COMPRESSED_MILLSTONE_BE.get();
    }
}
