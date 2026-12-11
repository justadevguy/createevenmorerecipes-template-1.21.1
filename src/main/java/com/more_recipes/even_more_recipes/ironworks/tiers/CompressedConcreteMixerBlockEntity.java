package com.more_recipes.even_more_recipes.ironworks.tiers;

import com.more_recipes.even_more_recipes.fluids.concrete.ConcreteMixerBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Compressed Concrete Mixer BE: 8x stress impact (48 SU/RPM), 8x tank capacity, 2x speed.
 */
public class CompressedConcreteMixerBlockEntity extends ConcreteMixerBlockEntity {

    public static final double STRESS_IMPACT = ConcreteMixerBlockEntity.STRESS_IMPACT * 8;

    public CompressedConcreteMixerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void tick() {
        super.tick();
        if (level != null && !level.isClientSide) {
            super.tick();
        }
    }
}
