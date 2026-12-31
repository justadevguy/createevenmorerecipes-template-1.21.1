package com.more_recipes.even_more_recipes.casing_expansion.logistics;

import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.casing_expansion.CasingTier;
import com.more_recipes.even_more_recipes.compressed_frogport.CompressedFrogportBlock;
import com.simibubi.create.content.logistics.packagePort.frogport.FrogportBlockEntity;

import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Tiered Frogport (Cast Iron, Steel, Titanium). Subclasses {@link CompressedFrogportBlock} so Create's frogport
 * item, reach, and placement mixins apply automatically using {@link #reach()}.
 */
public class TieredFrogportBlock extends CompressedFrogportBlock {

    private final CasingTier tier;
    private final Supplier<BlockEntityType<? extends FrogportBlockEntity>> beType;

    public TieredFrogportBlock(Properties properties, CasingTier tier,
                               Supplier<BlockEntityType<? extends FrogportBlockEntity>> beType) {
        super(properties);
        this.tier = tier;
        this.beType = beType;
    }

    public CasingTier tier() {
        return tier;
    }

    @Override
    public int reach() {
        return tier.frogportReach;
    }

    @Override
    public BlockEntityType<? extends FrogportBlockEntity> getBlockEntityType() {
        return beType.get();
    }
}
