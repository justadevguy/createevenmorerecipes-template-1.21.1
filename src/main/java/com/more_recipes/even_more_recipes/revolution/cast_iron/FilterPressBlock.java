package com.more_recipes.even_more_recipes.revolution.cast_iron;

import com.more_recipes.even_more_recipes.revolution.ManualMachineBlock;

/**
 * Cast Iron-tier Filter Press: squeezes wet items/kelp/sugarcane/slurry feeds into pressed items and water filtrate.
 */
public class FilterPressBlock extends ManualMachineBlock<FilterPressBlockEntity> {

    public FilterPressBlock(Properties properties) {
        super(properties, FilterPressBlockEntity.class, () -> CastIronMachines.FILTER_PRESS.type().get());
    }
}
