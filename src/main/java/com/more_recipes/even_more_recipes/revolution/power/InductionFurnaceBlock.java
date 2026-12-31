package com.more_recipes.even_more_recipes.revolution.power;

import com.more_recipes.even_more_recipes.revolution.ManualMachineBlock;

/**
 * Steel-tier Induction Arc Furnace: high-speed fuel-free smelting powered purely by high Rotational Force (64+ RPM).
 */
public class InductionFurnaceBlock extends ManualMachineBlock<InductionFurnaceBlockEntity> {

    public InductionFurnaceBlock(Properties properties) {
        super(properties, InductionFurnaceBlockEntity.class, () -> SteelPower.INDUCTION_FURNACE.type().get());
    }
}
