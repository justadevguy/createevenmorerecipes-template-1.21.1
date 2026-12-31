package com.more_recipes.even_more_recipes.casing_expansion.logistics;

import com.simibubi.create.content.logistics.stockTicker.StockTickerBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Distinct {@link StockTickerBlockEntity} subclass for the Titanium Logistics Terminal. */
public class TitaniumLogisticsTerminalBlockEntity extends StockTickerBlockEntity {

    public TitaniumLogisticsTerminalBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }
}
