package com.more_recipes.even_more_recipes.supercompressed;

import com.more_recipes.even_more_recipes.compressed_drain.CompressedItemDrainBlockEntity;
import com.more_recipes.even_more_recipes.compressed_kinetics.CompressionTier;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** The Compressed Item Drain with a {@value #SUPER_CAPACITY} mB tank that empties 1.5x faster (see the spout). */
public class SupercompressedItemDrainBlockEntity extends CompressedItemDrainBlockEntity {

    public static final int SUPER_CAPACITY = CAPACITY * CompressionTier.SUPER_TANK_FACTOR;

    public SupercompressedItemDrainBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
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
        // processingTicks sits at FILLING_TIME until the client has the server's word, and the finish is at 5.
        if (level != null && processingTicks > 6 && processingTicks < FILLING_TIME && (level.getGameTime() & 1) == 0)
            processingTicks--;
        super.tick();
    }
}
