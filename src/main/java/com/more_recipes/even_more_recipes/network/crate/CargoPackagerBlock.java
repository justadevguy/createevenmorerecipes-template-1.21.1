package com.more_recipes.even_more_recipes.network.crate;

import com.more_recipes.even_more_recipes.compressed_packager.CompressedPackagerBlock;
import com.more_recipes.even_more_recipes.network.NetworkTier;
import com.simibubi.create.content.logistics.packager.PackagerBlockEntity;

import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * A Compressed Packager that packs Cargo Crates. Extending the Compressed Packager keeps every widened
 * {@code AllBlocks.PACKAGER} check ({@code CompressedPackager.isPackager}) and the Packager Drive speed-up.
 */
public class CargoPackagerBlock extends CompressedPackagerBlock {

    public CargoPackagerBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntityType<? extends PackagerBlockEntity> getBlockEntityType() {
        return NetworkTier.CARGO_PACKAGER_BE.get();
    }
}
