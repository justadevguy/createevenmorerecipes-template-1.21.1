package com.more_recipes.even_more_recipes.frontier.calloy_machines;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlock;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** Calloy Rolling Mill: presses ingots to plates/sheets in bulk at 2x speed. */
public class CalloyRollingMillBlock extends WorkshopMachineBlock<CalloyRollingMillBlockEntity> {

    public CalloyRollingMillBlock(Properties properties) {
        super(properties, false);
    }

    @Override
    public Class<CalloyRollingMillBlockEntity> getBlockEntityClass() {
        return CalloyRollingMillBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends CalloyRollingMillBlockEntity> getBlockEntityType() {
        return CalloyMachines.ROLLING_MILL.type().get();
    }
}
