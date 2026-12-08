package com.more_recipes.even_more_recipes.millworks.mills;

import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlock;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** One block class for the three Workshop-base mills: shaft from below, block entity class and type given at registration. */
public class MillBlock<BE extends WorkshopMachineBlockEntity<?>> extends WorkshopMachineBlock<BE> {

    private final Class<BE> beClass;
    private final Supplier<BlockEntityType<? extends BE>> beType;

    public MillBlock(Properties properties, Class<BE> beClass, Supplier<BlockEntityType<? extends BE>> beType) {
        super(properties, false);
        this.beClass = beClass;
        this.beType = beType;
    }

    @Override
    public Class<BE> getBlockEntityClass() {
        return beClass;
    }

    @Override
    public BlockEntityType<? extends BE> getBlockEntityType() {
        return beType.get();
    }
}
