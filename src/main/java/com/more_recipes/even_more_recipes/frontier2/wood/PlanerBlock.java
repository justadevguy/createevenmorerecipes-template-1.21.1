package com.more_recipes.even_more_recipes.frontier2.wood;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlock;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** See {@link PlanerBlockEntity}. */
public class PlanerBlock extends WorkshopMachineBlock<PlanerBlockEntity> {

    public PlanerBlock(Properties properties) {
        super(properties, false);
    }

    @Override
    public Class<PlanerBlockEntity> getBlockEntityClass() {
        return PlanerBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends PlanerBlockEntity> getBlockEntityType() {
        return WorkshopMachines.typeOf(this, Woodworks.PLANER.type().get());
    }
}
