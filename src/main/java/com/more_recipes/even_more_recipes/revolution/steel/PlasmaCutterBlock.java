package com.more_recipes.even_more_recipes.revolution.steel;

import com.more_recipes.even_more_recipes.revolution.ManualMachineBlock;

/**
 * Steel-tier Laser / Plasma Cutter: high-speed cutting powered by Fuel Gas / Producer Gas and Rotational Force.
 */
public class PlasmaCutterBlock extends ManualMachineBlock<PlasmaCutterBlockEntity> {

    public PlasmaCutterBlock(Properties properties) {
        super(properties, PlasmaCutterBlockEntity.class, () -> SteelManufacturing.PLASMA_CUTTER.type().get());
    }
}
