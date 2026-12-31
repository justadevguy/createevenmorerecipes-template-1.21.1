package com.more_recipes.even_more_recipes.revolution.bronze;

import com.more_recipes.even_more_recipes.revolution.ManualMachineBlock;

/**
 * Bronze-tier Rolling Mill: continuous high-speed sheet/plate roller with optional Coolant boost.
 */
public class RollingMillBlock extends ManualMachineBlock<RollingMillBlockEntity> {

    public RollingMillBlock(Properties properties) {
        super(properties, RollingMillBlockEntity.class, () -> BronzeMachines.ROLLING_MILL.type().get());
    }
}
