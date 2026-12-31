package com.more_recipes.even_more_recipes.frontier2.wood;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlock;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** See {@link CoopersBenchBlockEntity}. */
public class CoopersBenchBlock extends WorkshopMachineBlock<CoopersBenchBlockEntity> {

    public CoopersBenchBlock(Properties properties) {
        super(properties, false);
    }

    @Override
    public Class<CoopersBenchBlockEntity> getBlockEntityClass() {
        return CoopersBenchBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends CoopersBenchBlockEntity> getBlockEntityType() {
        return WorkshopMachines.typeOf(this, Woodworks.COOPERS_BENCH.type().get());
    }
}
