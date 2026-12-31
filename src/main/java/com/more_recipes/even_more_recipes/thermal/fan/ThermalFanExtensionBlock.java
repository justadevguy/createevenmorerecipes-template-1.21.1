package com.more_recipes.even_more_recipes.thermal.fan;

import com.more_recipes.even_more_recipes.fan_extension.FanExtensionBlock;
import com.more_recipes.even_more_recipes.thermal.Thermal;

/**
 * The Thermal Fan Extension: a Fan Extension with a forged-bronze shell that boosts its Encased Fan 1.5x harder
 * (3x / 6x / 9x) for 2x the stress per RPM (4 / 8 / 12). Everything else is the Fan Extension's; the Thermal tier is the
 * {@code thermal} flag of the extension framework ({@code ExtensionBlockEntity.boostScale / stressScale}).
 */
public class ThermalFanExtensionBlock extends FanExtensionBlock {

    public ThermalFanExtensionBlock(Properties properties) {
        super(properties, true, () -> Thermal.THERMAL_FAN_EXTENSION_BE.get());
    }
}
