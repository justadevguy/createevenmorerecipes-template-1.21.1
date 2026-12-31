package com.more_recipes.even_more_recipes.workshop.gravel;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlock;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** The Rock Breaker (see {@link RockBreakerBlockEntity}). */
public class RockBreakerBlock extends WorkshopMachineBlock<RockBreakerBlockEntity> {

    public RockBreakerBlock(Properties properties) {
        super(properties, false);
    }

    @Override
    public Class<RockBreakerBlockEntity> getBlockEntityClass() {
        return RockBreakerBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends RockBreakerBlockEntity> getBlockEntityType() {
        return WorkshopMachines.typeOf(this, GravelSupply.BREAKER.type().get());
    }
}
