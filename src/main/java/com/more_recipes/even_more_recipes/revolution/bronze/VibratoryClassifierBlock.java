package com.more_recipes.even_more_recipes.revolution.bronze;

import com.more_recipes.even_more_recipes.revolution.ManualMachineBlock;

/**
 * Bronze-tier Vibratory Classifier: splits mixed item streams into 3 sorted output lanes.
 */
public class VibratoryClassifierBlock extends ManualMachineBlock<VibratoryClassifierBlockEntity> {

    public VibratoryClassifierBlock(Properties properties) {
        super(properties, VibratoryClassifierBlockEntity.class, () -> BronzeMachines.VIBRATORY_CLASSIFIER.type().get());
    }
}
