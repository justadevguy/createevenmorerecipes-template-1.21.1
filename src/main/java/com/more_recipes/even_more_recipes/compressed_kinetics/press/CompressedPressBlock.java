package com.more_recipes.even_more_recipes.compressed_kinetics.press;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.content.kinetics.press.MechanicalPressBlock;
import com.simibubi.create.content.kinetics.press.MechanicalPressBlockEntity;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** Create's press with its own block entity type (see {@link CompressedPressBlockEntity}). */
public class CompressedPressBlock extends MechanicalPressBlock {

    /** Stress per RPM compared to Create's press. */
    public static final double STRESS_MULTIPLIER = 8;

    public CompressedPressBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntityType<? extends MechanicalPressBlockEntity> getBlockEntityType() {
        return CreateEvenMoreRecipes.COMPRESSED_PRESS_BE.get();
    }
}
