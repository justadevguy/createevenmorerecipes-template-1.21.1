package com.more_recipes.even_more_recipes.supercompressed;

import com.more_recipes.even_more_recipes.compressed_kinetics.CompressionTier;
import com.more_recipes.even_more_recipes.compressed_kinetics.millstone.CompressedMillstoneBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Compressed Millstone, 1.5x faster again ({@value #SUPER_SPEED}x Create's speed). It still grinds the whole
 * input slot per cycle, which is a single stack (64): the 2x batch of the tier cannot show on a one-slot input.
 */
public class SupercompressedMillstoneBlockEntity extends CompressedMillstoneBlockEntity {

    public static final int SUPER_SPEED = (int) (SPEED_MULTIPLIER * CompressionTier.SUPER_SPEED_FACTOR);

    public SupercompressedMillstoneBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public CompressionTier compressionTier() {
        return CompressionTier.SUPER;
    }

    @Override
    protected int speedMultiplier() {
        return SUPER_SPEED;
    }
}
