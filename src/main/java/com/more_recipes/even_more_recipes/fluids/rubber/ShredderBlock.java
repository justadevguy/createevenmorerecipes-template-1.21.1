package com.more_recipes.even_more_recipes.fluids.rubber;

import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlock;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;

import net.minecraft.world.level.block.entity.BlockEntityType;

public class ShredderBlock extends WorkshopMachineBlock<ShredderBlockEntity> {

    private final Supplier<? extends BlockEntityType<? extends ShredderBlockEntity>> type;

    public ShredderBlock(Properties properties, boolean compressed, Supplier<? extends BlockEntityType<? extends ShredderBlockEntity>> type) {
        super(properties, compressed);
        this.type = type;
    }

    @Override
    public Class<ShredderBlockEntity> getBlockEntityClass() {
        return ShredderBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends ShredderBlockEntity> getBlockEntityType() {
        return WorkshopMachines.typeOf(this, type.get());
    }
}
