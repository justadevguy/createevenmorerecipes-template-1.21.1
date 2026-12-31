package com.more_recipes.even_more_recipes.workshop.composter;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlock;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** Composter Drum and Compressed Composter Drum (see {@link ComposterDrumBlockEntity}). */
public class ComposterDrumBlock extends WorkshopMachineBlock<ComposterDrumBlockEntity> {

    public ComposterDrumBlock(Properties properties, boolean compressed) {
        super(properties, compressed);
    }

    @Override
    public Class<ComposterDrumBlockEntity> getBlockEntityClass() {
        return ComposterDrumBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends ComposterDrumBlockEntity> getBlockEntityType() {
        return WorkshopMachines.typeOf(this, isCompressed() ? ComposterDrums.COMPRESSED_DRUM.type().get() : ComposterDrums.DRUM.type().get());
    }
}
