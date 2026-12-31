package com.more_recipes.even_more_recipes.fluids.rubber;

import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlock;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;

import net.minecraft.world.level.block.entity.BlockEntityType;

public class CalenderBlock extends WorkshopMachineBlock<CalenderBlockEntity> {

    private final Supplier<? extends BlockEntityType<? extends CalenderBlockEntity>> type;

    public CalenderBlock(Properties properties, boolean compressed, Supplier<? extends BlockEntityType<? extends CalenderBlockEntity>> type) {
        super(properties, compressed);
        this.type = type;
    }

    @Override
    public Class<CalenderBlockEntity> getBlockEntityClass() {
        return CalenderBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends CalenderBlockEntity> getBlockEntityType() {
        return WorkshopMachines.typeOf(this, type.get());
    }
}
