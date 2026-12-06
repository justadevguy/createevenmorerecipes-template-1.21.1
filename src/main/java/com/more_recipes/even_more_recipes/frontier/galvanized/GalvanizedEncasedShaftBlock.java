package com.more_recipes.even_more_recipes.frontier.galvanized;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedShaftBlock;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** Create's Encased Shaft under the Galvanized Casing, with its own block entity type (like the Steel one). */
public class GalvanizedEncasedShaftBlock extends EncasedShaftBlock {

    public GalvanizedEncasedShaftBlock(Properties properties) {
        super(properties, GalvanizedCasing.GALVANIZED_CASING::get);
    }

    @Override
    public BlockEntityType<? extends KineticBlockEntity> getBlockEntityType() {
        return GalvanizedCasing.GALVANIZED_ENCASED_SHAFT_BE.get();
    }
}
