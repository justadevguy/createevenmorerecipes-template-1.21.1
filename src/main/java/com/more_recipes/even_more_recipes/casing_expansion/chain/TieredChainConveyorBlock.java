package com.more_recipes.even_more_recipes.casing_expansion.chain;

import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.casing_expansion.CasingTier;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorBlock;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorBlockEntity;

import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Tiered Chain Conveyor subclass (Cast Iron, Steel, Titanium). Each tier has its own {@link BlockEntityType}
 * while allowing incremental cross-tier linking with Create's and each other's hubs.
 */
public class TieredChainConveyorBlock extends ChainConveyorBlock {

    private final CasingTier tier;
    private final Supplier<BlockEntityType<? extends ChainConveyorBlockEntity>> beType;

    public TieredChainConveyorBlock(Properties properties, CasingTier tier,
                                    Supplier<BlockEntityType<? extends ChainConveyorBlockEntity>> beType) {
        super(properties);
        this.tier = tier;
        this.beType = beType;
    }

    public CasingTier tier() {
        return tier;
    }

    @Override
    public BlockEntityType<? extends ChainConveyorBlockEntity> getBlockEntityType() {
        return beType.get();
    }
}
