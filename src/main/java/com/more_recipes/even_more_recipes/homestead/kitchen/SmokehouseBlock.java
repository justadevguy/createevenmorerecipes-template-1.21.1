package com.more_recipes.even_more_recipes.homestead.kitchen;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlock;

import net.minecraft.world.level.block.entity.BlockEntityType;

public class SmokehouseBlock extends WorkshopMachineBlock<SmokehouseBlockEntity> {

    public SmokehouseBlock(Properties properties, boolean compressed) {
        super(properties, compressed);
    }

    @Override
    public Class<SmokehouseBlockEntity> getBlockEntityClass() {
        return SmokehouseBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends SmokehouseBlockEntity> getBlockEntityType() {
        return WorkshopMachines.typeOf(this, isCompressed() ? HomesteadKitchen.COMPRESSED_SMOKEHOUSE.type().get()
                              : HomesteadKitchen.SMOKEHOUSE.type().get());
    }
}
