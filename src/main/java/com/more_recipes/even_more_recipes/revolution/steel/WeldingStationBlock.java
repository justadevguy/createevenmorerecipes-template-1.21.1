package com.more_recipes.even_more_recipes.revolution.steel;

import com.more_recipes.even_more_recipes.revolution.ManualMachineBlock;

/**
 * Steel-tier Industrial Welding Station: joins casings, frames, and pipes using Fuel Gas / Producer Gas.
 */
public class WeldingStationBlock extends ManualMachineBlock<WeldingStationBlockEntity> {

    public WeldingStationBlock(Properties properties) {
        super(properties, WeldingStationBlockEntity.class, () -> SteelManufacturing.WELDING_STATION.type().get());
    }
}
