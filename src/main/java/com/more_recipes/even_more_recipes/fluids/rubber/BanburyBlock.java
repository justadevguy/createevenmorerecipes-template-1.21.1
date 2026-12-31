package com.more_recipes.even_more_recipes.fluids.rubber;

import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlock;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;

import net.minecraft.world.level.block.entity.BlockEntityType;

public class BanburyBlock extends WorkshopMachineBlock<BanburyBlockEntity> {

    private final Supplier<? extends BlockEntityType<? extends BanburyBlockEntity>> type;

    public BanburyBlock(Properties properties, boolean compressed, Supplier<? extends BlockEntityType<? extends BanburyBlockEntity>> type) {
        super(properties, compressed);
        this.type = type;
    }

    @Override
    public Class<BanburyBlockEntity> getBlockEntityClass() {
        return BanburyBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends BanburyBlockEntity> getBlockEntityType() {
        return WorkshopMachines.typeOf(this, type.get());
    }
}
