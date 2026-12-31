package com.more_recipes.even_more_recipes.frontier2.fibre;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlock;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** See {@link RettingTankBlockEntity}. */
public class RettingTankBlock extends WorkshopMachineBlock<RettingTankBlockEntity> {

    public RettingTankBlock(Properties properties) {
        super(properties, false);
    }

    @Override
    public Class<RettingTankBlockEntity> getBlockEntityClass() {
        return RettingTankBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends RettingTankBlockEntity> getBlockEntityType() {
        return WorkshopMachines.typeOf(this, Fibre.RETTING_TANK.type().get());
    }
}
