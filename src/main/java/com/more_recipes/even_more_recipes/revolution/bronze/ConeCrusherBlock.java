package com.more_recipes.even_more_recipes.revolution.bronze;

import com.more_recipes.even_more_recipes.revolution.ManualMachineBlock;

/**
 * Bronze-tier Cone Crusher: top-fed continuous bulk crusher for crushing and milling recipes.
 */
public class ConeCrusherBlock extends ManualMachineBlock<ConeCrusherBlockEntity> {

    public ConeCrusherBlock(Properties properties) {
        super(properties, ConeCrusherBlockEntity.class, () -> BronzeMachines.CONE_CRUSHER.type().get());
    }
}
