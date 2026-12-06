package com.more_recipes.even_more_recipes.frontier.galvanized;

import com.simibubi.create.content.kinetics.simpleRelays.SimpleKineticBlockEntity;
import com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedCogwheelBlock;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** Create's Encased Cogwheel / Large Cogwheel under the Galvanized Casing, with its own block entity types. */
public class GalvanizedEncasedCogwheelBlock extends EncasedCogwheelBlock {

    public GalvanizedEncasedCogwheelBlock(Properties properties, boolean large) {
        super(properties, large, GalvanizedCasing.GALVANIZED_CASING::get);
    }

    @Override
    public BlockEntityType<? extends SimpleKineticBlockEntity> getBlockEntityType() {
        return isLarge ? GalvanizedCasing.GALVANIZED_ENCASED_LARGE_COGWHEEL_BE.get()
            : GalvanizedCasing.GALVANIZED_ENCASED_COGWHEEL_BE.get();
    }
}
