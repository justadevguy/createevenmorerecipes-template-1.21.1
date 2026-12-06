package com.more_recipes.even_more_recipes.infrastructure.casing;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedShaftBlock;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** Create's Encased Shaft under the Bronze Casing, with its own block entity type (like the Steel one). */
public class BronzeEncasedShaftBlock extends EncasedShaftBlock {

    public BronzeEncasedShaftBlock(Properties properties) {
        super(properties, BronzeCasing.BRONZE_CASING::get);
    }

    @Override
    public BlockEntityType<? extends KineticBlockEntity> getBlockEntityType() {
        return BronzeCasing.BRONZE_ENCASED_SHAFT_BE.get();
    }
}
