package com.more_recipes.even_more_recipes.thermal.fan;

import com.more_recipes.even_more_recipes.fan_extension.FanExtensionBlock;
import com.more_recipes.even_more_recipes.fan_extension.FanExtensionBlockEntity;
import com.more_recipes.even_more_recipes.thermal.Thermal;

import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * The Thermal Fan Extension: a Fan Extension with a forged-bronze shell that boosts its Encased Fan 1.5x harder.
 * Everything else (placement, shaft, FanBoost picking it up) is the Fan Extension's, because FanBoost only tests
 * for {@link FanExtensionBlockEntity} and {@link FanExtensionBlock#FACING}. It only needs its own block entity type.
 */
public class ThermalFanExtensionBlock extends FanExtensionBlock {

    public ThermalFanExtensionBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntityType<? extends FanExtensionBlockEntity> getBlockEntityType() {
        return Thermal.THERMAL_FAN_EXTENSION_BE.get();
    }
}
