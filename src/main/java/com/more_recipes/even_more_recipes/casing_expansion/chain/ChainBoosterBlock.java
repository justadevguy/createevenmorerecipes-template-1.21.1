package com.more_recipes.even_more_recipes.casing_expansion.chain;

import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.casing_expansion.CasingTier;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Chain Conveyor Booster (Steel &amp; Titanium): mounts directly above or below a Chain Conveyor hub to provide
 * zero-cost route bridging, address prefix rewriting metadata, and live Display Link throughput monitoring.
 */
public class ChainBoosterBlock extends Block implements IBE<ChainBoosterBlockEntity> {

    private final CasingTier tier;
    private final Supplier<BlockEntityType<? extends ChainBoosterBlockEntity>> beType;

    public ChainBoosterBlock(Properties properties, CasingTier tier,
                             Supplier<BlockEntityType<? extends ChainBoosterBlockEntity>> beType) {
        super(properties);
        this.tier = tier;
        this.beType = beType;
    }

    public CasingTier tier() {
        return tier;
    }

    @Override
    public Class<ChainBoosterBlockEntity> getBlockEntityClass() {
        return ChainBoosterBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends ChainBoosterBlockEntity> getBlockEntityType() {
        return beType.get();
    }
}
