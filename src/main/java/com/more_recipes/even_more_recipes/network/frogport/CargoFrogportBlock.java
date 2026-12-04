package com.more_recipes.even_more_recipes.network.frogport;

import com.more_recipes.even_more_recipes.compressed_frogport.CompressedFrogportBlock;
import com.more_recipes.even_more_recipes.network.NetworkTier;
import com.simibubi.create.content.logistics.packagePort.frogport.FrogportBlockEntity;

import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * A Compressed Frogport that carries Cargo Crates, reaches {@link #REACH} blocks and throws {@link #SPEED_MULTIPLIER}
 * times as fast. Extending the Compressed Frogport keeps every widened frogport check.
 */
public class CargoFrogportBlock extends CompressedFrogportBlock {

    public static final int REACH = 24;
    public static final float SPEED_MULTIPLIER = 2;

    public CargoFrogportBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntityType<? extends FrogportBlockEntity> getBlockEntityType() {
        return NetworkTier.CARGO_FROGPORT_BE.get();
    }

    @Override
    public int reach() {
        return REACH;
    }
}
