package com.more_recipes.even_more_recipes.titanium.decor;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedShaftBlock;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** Create's Encased Shaft under the Titanium Casing, with its own block entity type. */
public class TitaniumEncasedShaftBlock extends EncasedShaftBlock {

    public TitaniumEncasedShaftBlock(Properties properties) {
        super(properties, TitaniumDecor.TITANIUM_CASING::get);
    }

    @Override
    public BlockEntityType<? extends KineticBlockEntity> getBlockEntityType() {
        return TitaniumDecor.TITANIUM_ENCASED_SHAFT_BE.get();
    }
}
