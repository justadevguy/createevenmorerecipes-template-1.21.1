package com.more_recipes.even_more_recipes.ironworks.hammer;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlock;

import net.minecraft.world.level.block.entity.BlockEntityType;

public class CastIronTripHammerBlock extends WorkshopMachineBlock<CastIronTripHammerBlockEntity> {

    public CastIronTripHammerBlock(Properties properties, boolean compressed) {
        super(properties, compressed);
    }

    @Override
    public Class<CastIronTripHammerBlockEntity> getBlockEntityClass() {
        return CastIronTripHammerBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends CastIronTripHammerBlockEntity> getBlockEntityType() {
        return CastIronTripHammers.CAST_IRON_TRIP_HAMMER.type().get();
    }
}
