package com.more_recipes.even_more_recipes.network.port;

import com.more_recipes.even_more_recipes.compressed_packager.CompressedPackagerBlock;
import com.more_recipes.even_more_recipes.network.NetworkTier;
import com.simibubi.create.content.logistics.packager.PackagerBlockEntity;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** The Production Port (see {@link ProductionPortBlockEntity}). */
public class ProductionPortBlock extends CompressedPackagerBlock {

    public ProductionPortBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntityType<? extends PackagerBlockEntity> getBlockEntityType() {
        return NetworkTier.PRODUCTION_PORT_BE.get();
    }
}
