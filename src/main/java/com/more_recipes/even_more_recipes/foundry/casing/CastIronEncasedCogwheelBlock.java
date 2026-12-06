package com.more_recipes.even_more_recipes.foundry.casing;

import com.simibubi.create.content.kinetics.simpleRelays.SimpleKineticBlockEntity;
import com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedCogwheelBlock;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** Create's Encased Cogwheel / Large Cogwheel under the Cast Iron Casing, with its own block entity types. */
public class CastIronEncasedCogwheelBlock extends EncasedCogwheelBlock {

    public CastIronEncasedCogwheelBlock(Properties properties, boolean large) {
        super(properties, large, CastIronCasing.CAST_IRON_CASING::get);
    }

    @Override
    public BlockEntityType<? extends SimpleKineticBlockEntity> getBlockEntityType() {
        return isLarge ? CastIronCasing.CAST_IRON_ENCASED_LARGE_COGWHEEL_BE.get()
            : CastIronCasing.CAST_IRON_ENCASED_COGWHEEL_BE.get();
    }
}
