package com.more_recipes.even_more_recipes.homestead.dairy;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlock;

import net.minecraft.world.level.block.entity.BlockEntityType;

public class DairyChurnBlock extends WorkshopMachineBlock<DairyChurnBlockEntity> {

    public DairyChurnBlock(Properties properties, boolean compressed) {
        super(properties, compressed);
    }

    @Override
    public Class<DairyChurnBlockEntity> getBlockEntityClass() {
        return DairyChurnBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends DairyChurnBlockEntity> getBlockEntityType() {
        return WorkshopMachines.typeOf(this, isCompressed() ? HomesteadDairy.COMPRESSED_DAIRY_CHURN.type().get()
                              : HomesteadDairy.DAIRY_CHURN.type().get());
    }
}
