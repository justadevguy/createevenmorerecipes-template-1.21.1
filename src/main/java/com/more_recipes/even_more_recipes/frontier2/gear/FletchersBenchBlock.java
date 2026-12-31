package com.more_recipes.even_more_recipes.frontier2.gear;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlock;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** See {@link FletchersBenchBlockEntity}. */
public class FletchersBenchBlock extends WorkshopMachineBlock<FletchersBenchBlockEntity> {

    public FletchersBenchBlock(Properties properties) {
        super(properties, false);
    }

    @Override
    public Class<FletchersBenchBlockEntity> getBlockEntityClass() {
        return FletchersBenchBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends FletchersBenchBlockEntity> getBlockEntityType() {
        return WorkshopMachines.typeOf(this, Gear.FLETCHERS_BENCH.type().get());
    }
}
