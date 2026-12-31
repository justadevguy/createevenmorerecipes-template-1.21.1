package com.more_recipes.even_more_recipes.supercompressed;

import com.more_recipes.even_more_recipes.compressed_kinetics.CompressionTier;
import com.more_recipes.even_more_recipes.compressed_spout.CompressedSpoutBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Compressed Spout with a {@value #SUPER_CAPACITY} mB tank that fills 1.5x faster. Every other tick of a fill
 * it counts one tick extra off Create's timer (never past the last 6, where the fill itself happens).
 */
public class SupercompressedSpoutBlockEntity extends CompressedSpoutBlockEntity {

    public static final int SUPER_CAPACITY = CAPACITY * CompressionTier.SUPER_TANK_FACTOR;

    public SupercompressedSpoutBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected int capacity() {
        return SUPER_CAPACITY;
    }

    @Override
    public CompressionTier compressionTier() {
        return CompressionTier.SUPER;
    }

    @Override
    public void tick() {
        // Create's spout starts a fill at FILLING_TIME and works at 5; skip a tick now and then in between.
        if (level != null && processingTicks > 6 && processingTicks < FILLING_TIME && (level.getGameTime() & 1) == 0)
            processingTicks--;
        super.tick();
    }
}
