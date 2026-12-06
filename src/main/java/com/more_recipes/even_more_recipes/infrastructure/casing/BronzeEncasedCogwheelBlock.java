package com.more_recipes.even_more_recipes.infrastructure.casing;

import com.simibubi.create.content.kinetics.simpleRelays.SimpleKineticBlockEntity;
import com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedCogwheelBlock;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** Create's Encased Cogwheel / Large Cogwheel under the Bronze Casing, with its own block entity types. */
public class BronzeEncasedCogwheelBlock extends EncasedCogwheelBlock {

    public BronzeEncasedCogwheelBlock(Properties properties, boolean large) {
        super(properties, large, BronzeCasing.BRONZE_CASING::get);
    }

    @Override
    public BlockEntityType<? extends SimpleKineticBlockEntity> getBlockEntityType() {
        return isLarge ? BronzeCasing.BRONZE_ENCASED_LARGE_COGWHEEL_BE.get()
            : BronzeCasing.BRONZE_ENCASED_COGWHEEL_BE.get();
    }
}
