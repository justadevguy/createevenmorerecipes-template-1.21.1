package com.more_recipes.even_more_recipes.frontier.calloy;

import com.simibubi.create.content.kinetics.simpleRelays.SimpleKineticBlockEntity;
import com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedCogwheelBlock;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** Create's Encased Cogwheel / Large Cogwheel under the Calloy Casing, with its own block entity types. */
public class CalloyEncasedCogwheelBlock extends EncasedCogwheelBlock {

    public CalloyEncasedCogwheelBlock(Properties properties, boolean large) {
        super(properties, large, CalloyCasing.CALLOY_CASING::get);
    }

    @Override
    public BlockEntityType<? extends SimpleKineticBlockEntity> getBlockEntityType() {
        return isLarge ? CalloyCasing.CALLOY_ENCASED_LARGE_COGWHEEL_BE.get()
            : CalloyCasing.CALLOY_ENCASED_COGWHEEL_BE.get();
    }
}
