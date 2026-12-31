package com.more_recipes.even_more_recipes.casing_expansion.logistics;

import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.casing_expansion.CasingTier;
import com.more_recipes.even_more_recipes.compressed_packager.CompressedPackagerBlock;
import com.simibubi.create.content.logistics.packager.PackagerBlockEntity;

import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Tiered Packager (Cast Iron, Steel, Titanium). Subclasses {@link CompressedPackagerBlock} so all existing
 * packager widening mixins and Packager Drives recognize it automatically.
 */
public class TieredPackagerBlock extends CompressedPackagerBlock {

    private final CasingTier tier;
    private final Supplier<BlockEntityType<? extends PackagerBlockEntity>> beType;

    public TieredPackagerBlock(Properties properties, CasingTier tier,
                               Supplier<BlockEntityType<? extends PackagerBlockEntity>> beType) {
        super(properties);
        this.tier = tier;
        this.beType = beType;
    }

    public CasingTier tier() {
        return tier;
    }

    @Override
    public BlockEntityType<? extends PackagerBlockEntity> getBlockEntityType() {
        return beType.get();
    }
}
