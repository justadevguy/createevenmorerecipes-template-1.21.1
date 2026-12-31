package com.more_recipes.even_more_recipes.fluids.lube;

import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlock;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;

import net.minecraft.world.level.block.entity.BlockEntityType;

public class BatchPlantBlock extends WorkshopMachineBlock<BatchPlantBlockEntity> {

    private final Supplier<? extends BlockEntityType<? extends BatchPlantBlockEntity>> type;

    public BatchPlantBlock(Properties properties, boolean compressed,
                           Supplier<? extends BlockEntityType<? extends BatchPlantBlockEntity>> type) {
        super(properties, compressed);
        this.type = type;
    }

    @Override
    public Class<BatchPlantBlockEntity> getBlockEntityClass() {
        return BatchPlantBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends BatchPlantBlockEntity> getBlockEntityType() {
        return WorkshopMachines.typeOf(this, type.get());
    }
}
