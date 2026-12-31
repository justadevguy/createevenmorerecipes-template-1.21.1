package com.more_recipes.even_more_recipes.revolution.steel;

import com.more_recipes.even_more_recipes.revolution.ManualMachineBlock;

/**
 * Steel-tier CNC Milling Center: programmable Machining Blueprint machine for one-step mechanism/part assembly.
 */
public class CncMillBlock extends ManualMachineBlock<CncMillBlockEntity> {

    public CncMillBlock(Properties properties) {
        super(properties, CncMillBlockEntity.class, () -> SteelManufacturing.CNC_MILL.type().get());
    }
}
