package com.more_recipes.even_more_recipes.compressed_kinetics.mixer;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.content.kinetics.mixer.MechanicalMixerBlock;
import com.simibubi.create.content.kinetics.mixer.MechanicalMixerBlockEntity;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** Create's mixer with its own block entity type (see {@link CompressedMixerBlockEntity}). */
public class CompressedMixerBlock extends MechanicalMixerBlock {

    /** Stress per RPM compared to Create's mixer. */
    public static final double STRESS_MULTIPLIER = 8;

    public CompressedMixerBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntityType<? extends MechanicalMixerBlockEntity> getBlockEntityType() {
        return CreateEvenMoreRecipes.COMPRESSED_MIXER_BE.get();
    }
}
