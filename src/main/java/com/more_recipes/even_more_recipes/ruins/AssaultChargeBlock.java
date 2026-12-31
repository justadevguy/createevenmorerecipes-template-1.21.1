package com.more_recipes.even_more_recipes.ruins;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** The Demolition Charge: a war horn that must be held, see AssaultChargeBlockEntity. */
public class AssaultChargeBlock extends WarHornBlock {
    public AssaultChargeBlock(Properties properties) {
        this(properties, 4);
    }

    /** Tier 5 is the Deep Charge: it takes diggers, and only goes off below sea level. */
    public AssaultChargeBlock(Properties properties, int tier) {
        super(properties, tier);
    }

    @Override
    public BlockEntityType<? extends SiegeHornBlockEntity> getBlockEntityType() {
        return Ruins.CHARGE_ENTITY.get();
    }
}
