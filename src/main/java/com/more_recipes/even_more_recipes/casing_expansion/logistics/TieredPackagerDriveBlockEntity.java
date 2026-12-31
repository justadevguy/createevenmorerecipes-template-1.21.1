package com.more_recipes.even_more_recipes.casing_expansion.logistics;

import com.more_recipes.even_more_recipes.casing_expansion.CasingTier;
import com.more_recipes.even_more_recipes.compressed_packager.PackagerDriveBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Higher-efficiency Packager Drive: Steel = 2x speed per 32 RPM, Titanium = 3x speed per 32 RPM.
 */
public class TieredPackagerDriveBlockEntity extends PackagerDriveBlockEntity {

    private final CasingTier tier;

    public TieredPackagerDriveBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, CasingTier tier) {
        super(type, pos, state);
        this.tier = tier;
    }

    public CasingTier tier() {
        return tier;
    }

    @Override
    public float speedMultiplier() {
        return 1.0f + Math.abs(getSpeed()) / tier.driveRpmPerStep;
    }
}
