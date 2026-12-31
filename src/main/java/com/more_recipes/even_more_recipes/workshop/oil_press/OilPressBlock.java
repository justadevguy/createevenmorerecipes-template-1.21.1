package com.more_recipes.even_more_recipes.workshop.oil_press;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlock;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** Seed Oil Press and Compressed Seed Oil Press (see {@link OilPressBlockEntity}). */
public class OilPressBlock extends WorkshopMachineBlock<OilPressBlockEntity> {

    public OilPressBlock(Properties properties, boolean compressed) {
        super(properties, compressed);
    }

    @Override
    public Class<OilPressBlockEntity> getBlockEntityClass() {
        return OilPressBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends OilPressBlockEntity> getBlockEntityType() {
        return WorkshopMachines.typeOf(this, isCompressed() ? OilPresses.COMPRESSED_PRESS.type().get() : OilPresses.PRESS.type().get());
    }
}
