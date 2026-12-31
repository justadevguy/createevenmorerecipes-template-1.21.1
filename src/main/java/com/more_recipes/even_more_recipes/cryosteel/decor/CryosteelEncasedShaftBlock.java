package com.more_recipes.even_more_recipes.cryosteel.decor;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedShaftBlock;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** Create's Encased Shaft under the Cryosteel Casing, with its own block entity type. */
public class CryosteelEncasedShaftBlock extends EncasedShaftBlock {

    public CryosteelEncasedShaftBlock(Properties properties) {
        super(properties, CryosteelDecor.CRYOSTEEL_CASING::get);
    }

    @Override
    public BlockEntityType<? extends KineticBlockEntity> getBlockEntityType() {
        return CryosteelDecor.CRYOSTEEL_ENCASED_SHAFT_BE.get();
    }
}
