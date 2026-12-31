package com.more_recipes.even_more_recipes.frontier.calloy;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedShaftBlock;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** Create's Encased Shaft under the Calloy Casing, with its own block entity type. */
public class CalloyEncasedShaftBlock extends EncasedShaftBlock {

    public CalloyEncasedShaftBlock(Properties properties) {
        super(properties, CalloyCasing.CALLOY_CASING::get);
    }

    @Override
    public BlockEntityType<? extends KineticBlockEntity> getBlockEntityType() {
        return CalloyCasing.CALLOY_ENCASED_SHAFT_BE.get();
    }
}
