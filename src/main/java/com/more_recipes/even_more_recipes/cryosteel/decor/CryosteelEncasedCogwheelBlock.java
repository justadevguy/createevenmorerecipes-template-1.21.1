package com.more_recipes.even_more_recipes.cryosteel.decor;

import com.simibubi.create.content.kinetics.simpleRelays.SimpleKineticBlockEntity;
import com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedCogwheelBlock;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** Create's Encased Cogwheel / Large Cogwheel under the Cryosteel Casing, with its own block entity types. */
public class CryosteelEncasedCogwheelBlock extends EncasedCogwheelBlock {

    public CryosteelEncasedCogwheelBlock(Properties properties, boolean large) {
        super(properties, large, CryosteelDecor.CRYOSTEEL_CASING::get);
    }

    @Override
    public BlockEntityType<? extends SimpleKineticBlockEntity> getBlockEntityType() {
        return isLarge ? CryosteelDecor.CRYOSTEEL_ENCASED_LARGE_COGWHEEL_BE.get()
            : CryosteelDecor.CRYOSTEEL_ENCASED_COGWHEEL_BE.get();
    }
}
