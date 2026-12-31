package com.more_recipes.even_more_recipes.casing_expansion.logistics;

import com.more_recipes.even_more_recipes.casing_expansion.CasingExpansion;
import com.simibubi.create.content.logistics.stockTicker.StockTickerBlock;
import com.simibubi.create.content.logistics.stockTicker.StockTickerBlockEntity;

import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Titanium Logistics Terminal: upgraded stationary Stock Ticker with its own {@link BlockEntityType} and
 * cross-dimension {@code LogisticallyLinkedBehaviour} support.
 */
public class TitaniumLogisticsTerminalBlock extends StockTickerBlock {

    public TitaniumLogisticsTerminalBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntityType<? extends StockTickerBlockEntity> getBlockEntityType() {
        return CasingExpansion.TITANIUM_LOGISTICS_TERMINAL_BE.get();
    }
}
