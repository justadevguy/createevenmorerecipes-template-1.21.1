package com.more_recipes.even_more_recipes.casing_expansion.logistics;

import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.casing_expansion.CasingTier;
import com.more_recipes.even_more_recipes.compressed_packager.PackagerDriveBlock;
import com.more_recipes.even_more_recipes.compressed_packager.PackagerDriveBlockEntity;

import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Steel &amp; Titanium Packager Drive tiers. Drive any Compressed, Cargo, Cast Iron, Steel, or Titanium Packager
 * at higher speed-per-RPM ratios than the base Copper Packager Drive.
 */
public class TieredPackagerDriveBlock extends PackagerDriveBlock {

    private final CasingTier tier;
    private final Supplier<BlockEntityType<? extends PackagerDriveBlockEntity>> beType;

    public TieredPackagerDriveBlock(Properties properties, CasingTier tier,
                                    Supplier<BlockEntityType<? extends PackagerDriveBlockEntity>> beType) {
        super(properties);
        this.tier = tier;
        this.beType = beType;
    }

    public CasingTier tier() {
        return tier;
    }

    @Override
    public BlockEntityType<? extends PackagerDriveBlockEntity> getBlockEntityType() {
        return beType.get();
    }
}
