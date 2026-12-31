package com.more_recipes.even_more_recipes.fluids.rubber;

import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlock;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;

import net.minecraft.world.level.block.entity.BlockEntityType;

public class TyrePressBlock extends WorkshopMachineBlock<TyrePressBlockEntity> {

    private final Supplier<? extends BlockEntityType<? extends TyrePressBlockEntity>> type;

    public TyrePressBlock(Properties properties, boolean compressed, Supplier<? extends BlockEntityType<? extends TyrePressBlockEntity>> type) {
        super(properties, compressed);
        this.type = type;
    }

    @Override
    public Class<TyrePressBlockEntity> getBlockEntityClass() {
        return TyrePressBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends TyrePressBlockEntity> getBlockEntityType() {
        return WorkshopMachines.typeOf(this, type.get());
    }
}
