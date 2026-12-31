package com.more_recipes.even_more_recipes.workshop.loom;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlock;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** The Mechanical Loom (see {@link LoomBlockEntity}). */
public class LoomBlock extends WorkshopMachineBlock<LoomBlockEntity> {

    public LoomBlock(Properties properties) {
        super(properties, false);
    }

    @Override
    public Class<LoomBlockEntity> getBlockEntityClass() {
        return LoomBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends LoomBlockEntity> getBlockEntityType() {
        return WorkshopMachines.typeOf(this, Looms.LOOM.type().get());
    }
}
