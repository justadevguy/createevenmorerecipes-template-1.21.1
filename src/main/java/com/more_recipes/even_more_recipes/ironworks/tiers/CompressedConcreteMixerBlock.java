package com.more_recipes.even_more_recipes.ironworks.tiers;

import com.more_recipes.even_more_recipes.fluids.concrete.ConcreteMixerBlock;
import com.more_recipes.even_more_recipes.fluids.concrete.ConcreteMixerBlockEntity;

import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Compressed Concrete Mixer: 8x stress impact (48 SU/RPM), 8x tank capacity, 2x mixing speed.
 */
public class CompressedConcreteMixerBlock extends ConcreteMixerBlock {

    public CompressedConcreteMixerBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntityType<? extends ConcreteMixerBlockEntity> getBlockEntityType() {
        return IronWorksTiers.COMPRESSED_CONCRETE_MIXER_BE.get();
    }
}
