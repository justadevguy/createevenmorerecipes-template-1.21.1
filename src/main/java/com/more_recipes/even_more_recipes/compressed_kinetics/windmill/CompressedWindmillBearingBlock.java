package com.more_recipes.even_more_recipes.compressed_kinetics.windmill;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.content.contraptions.bearing.WindmillBearingBlock;
import com.simibubi.create.content.contraptions.bearing.WindmillBearingBlockEntity;

import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Create's windmill bearing with {@value #CAPACITY_MULTIPLIER}x the stress capacity. It spins at the same speed (the
 * number of sails decides that); Create's WindmillBearingBlockEntity does the work under our own block entity type.
 */
public class CompressedWindmillBearingBlock extends WindmillBearingBlock {

    /** Stress capacity per RPM compared to Create's windmill bearing. */
    public static final double CAPACITY_MULTIPLIER = 4;

    public CompressedWindmillBearingBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntityType<? extends WindmillBearingBlockEntity> getBlockEntityType() {
        return CreateEvenMoreRecipes.COMPRESSED_WINDMILL_BEARING_BE.get();
    }
}
