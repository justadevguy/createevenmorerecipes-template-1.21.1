package com.more_recipes.even_more_recipes.casing_expansion.logistics;

import com.more_recipes.even_more_recipes.casing_expansion.CasingExpansion;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Steel Stock Bridge: links cleanly to a Create Stock Network via {@code LogisticallyLinkedBehaviour} to expose
 * filtered/read-only summary metrics across factory wings without merging Stock Ticker categories.
 */
public class SteelStockBridgeBlock extends Block implements IBE<SteelStockBridgeBlockEntity> {

    public SteelStockBridgeBlock(Properties properties) {
        super(properties);
    }

    @Override
    public Class<SteelStockBridgeBlockEntity> getBlockEntityClass() {
        return SteelStockBridgeBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends SteelStockBridgeBlockEntity> getBlockEntityType() {
        return CasingExpansion.STEEL_STOCK_BRIDGE_BE.get();
    }
}
