package com.more_recipes.even_more_recipes.nature.timber;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlock;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** Sawmill and Compressed Sawmill (see {@link SawmillBlockEntity}). */
public class SawmillBlock extends WorkshopMachineBlock<SawmillBlockEntity> {

    public SawmillBlock(Properties properties, boolean compressed) {
        super(properties, compressed);
    }

    @Override
    public Class<SawmillBlockEntity> getBlockEntityClass() {
        return SawmillBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends SawmillBlockEntity> getBlockEntityType() {
        return WorkshopMachines.typeOf(this, isCompressed() ? Sawmills.COMPRESSED_SAWMILL.type().get() : Sawmills.SAWMILL.type().get());
    }
}
