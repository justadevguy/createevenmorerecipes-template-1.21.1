package com.more_recipes.even_more_recipes.supercompressed;

import com.more_recipes.even_more_recipes.compressed_kinetics.CompressionTier;
import com.more_recipes.even_more_recipes.compressed_kinetics.crusher.CompressedCrushingWheelControllerBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Compressed crushing controller, 1.5x faster again ({@value #SUPER_SPEED}x Create's) and closing three quarters
 * of the way from a bonus output's chance to 100% (75% becomes 93.75%) instead of half.
 */
public class SupercompressedCrushingWheelControllerBlockEntity extends CompressedCrushingWheelControllerBlockEntity {

    public static final float SUPER_SPEED = SPEED_MULTIPLIER * (float) CompressionTier.SUPER_SPEED_FACTOR;
    public static final float SUPER_CHANCE_SHARE = 0.75f;

    public SupercompressedCrushingWheelControllerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected float speedMultiplier() {
        return SUPER_SPEED;
    }

    @Override
    protected float chanceShare() {
        return SUPER_CHANCE_SHARE;
    }
}
