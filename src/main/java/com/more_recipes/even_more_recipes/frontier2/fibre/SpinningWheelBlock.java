package com.more_recipes.even_more_recipes.frontier2.fibre;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlock;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** See {@link SpinningWheelBlockEntity}. */
public class SpinningWheelBlock extends WorkshopMachineBlock<SpinningWheelBlockEntity> {

    public SpinningWheelBlock(Properties properties) {
        super(properties, false);
    }

    @Override
    public Class<SpinningWheelBlockEntity> getBlockEntityClass() {
        return SpinningWheelBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends SpinningWheelBlockEntity> getBlockEntityType() {
        return WorkshopMachines.typeOf(this, Fibre.SPINNING_WHEEL.type().get());
    }
}
