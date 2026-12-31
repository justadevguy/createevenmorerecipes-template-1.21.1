package com.more_recipes.even_more_recipes.revolution.cast_iron;

import com.more_recipes.even_more_recipes.revolution.ManualMachineBlock;

/**
 * Cast Iron-tier Hydraulic Drop Hammer: heavy fluid-assisted forge for bulk pressing.
 */
public class HydraulicHammerBlock extends ManualMachineBlock<HydraulicHammerBlockEntity> {

    public HydraulicHammerBlock(Properties properties) {
        super(properties, HydraulicHammerBlockEntity.class, () -> CastIronMachines.HYDRAULIC_HAMMER.type().get());
    }
}
