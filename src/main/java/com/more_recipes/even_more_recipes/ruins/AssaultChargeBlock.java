package com.more_recipes.even_more_recipes.ruins;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** The Demolition Charge: a war horn that must be held, see AssaultChargeBlockEntity. */
public class AssaultChargeBlock extends WarHornBlock {
    public AssaultChargeBlock(Properties properties) {
        super(properties, 4);
    }

    @Override
    public BlockEntityType<? extends SiegeHornBlockEntity> getBlockEntityType() {
        return Ruins.CHARGE_ENTITY.get();
    }
}
