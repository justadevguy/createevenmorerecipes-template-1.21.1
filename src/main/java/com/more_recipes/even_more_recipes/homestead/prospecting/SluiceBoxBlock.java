package com.more_recipes.even_more_recipes.homestead.prospecting;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlock;

import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Wooden Sluice Box & Compressed Sluice Box block.
 */
public class SluiceBoxBlock extends WorkshopMachineBlock<SluiceBoxBlockEntity> {

    public SluiceBoxBlock(Properties properties, boolean compressed) {
        super(properties, compressed);
    }

    @Override
    public Class<SluiceBoxBlockEntity> getBlockEntityClass() {
        return SluiceBoxBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends SluiceBoxBlockEntity> getBlockEntityType() {
        return WorkshopMachines.typeOf(this, isCompressed() ? HomesteadProspecting.COMPRESSED_SLUICE_BOX.type().get()
                              : HomesteadProspecting.SLUICE_BOX.type().get());
    }
}
