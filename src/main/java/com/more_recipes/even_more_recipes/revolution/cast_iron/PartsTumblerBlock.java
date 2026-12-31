package com.more_recipes.even_more_recipes.revolution.cast_iron;

import com.more_recipes.even_more_recipes.revolution.ManualMachineBlock;

/**
 * Cast Iron-tier Parts Tumbler: tumbles cast/stone parts to recover Casting Sand and Basic Slag (non-metal only).
 */
public class PartsTumblerBlock extends ManualMachineBlock<PartsTumblerBlockEntity> {

    public PartsTumblerBlock(Properties properties) {
        super(properties, PartsTumblerBlockEntity.class, () -> CastIronMachines.PARTS_TUMBLER.type().get());
    }
}
