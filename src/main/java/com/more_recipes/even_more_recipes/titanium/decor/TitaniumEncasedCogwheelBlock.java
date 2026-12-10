package com.more_recipes.even_more_recipes.titanium.decor;

import com.simibubi.create.content.kinetics.simpleRelays.SimpleKineticBlockEntity;
import com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedCogwheelBlock;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** Create's Encased Cogwheel / Large Cogwheel under the Titanium Casing, with its own block entity types. */
public class TitaniumEncasedCogwheelBlock extends EncasedCogwheelBlock {

    public TitaniumEncasedCogwheelBlock(Properties properties, boolean large) {
        super(properties, large, TitaniumDecor.TITANIUM_CASING::get);
    }

    @Override
    public BlockEntityType<? extends SimpleKineticBlockEntity> getBlockEntityType() {
        return isLarge ? TitaniumDecor.TITANIUM_ENCASED_LARGE_COGWHEEL_BE.get()
            : TitaniumDecor.TITANIUM_ENCASED_COGWHEEL_BE.get();
    }
}
