package com.more_recipes.even_more_recipes.thermal.fan;

import com.more_recipes.even_more_recipes.fan_extension.FanExtensionBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 1.5x the Fan Extension's speed-up (3x / 6x / 9x at under 128 / 128 / 256 RPM) for 2x its stress per RPM
 * (4 / 8 / 12 instead of 2 / 4 / 6).
 */
public class ThermalFanExtensionBlockEntity extends FanExtensionBlockEntity {

    public ThermalFanExtensionBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected int boostFor(int tier) {
        return tier * 3 / 2;
    }

    @Override
    protected float stressFor(int tier) {
        return tier * 2;
    }
}
