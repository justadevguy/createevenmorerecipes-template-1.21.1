package com.more_recipes.even_more_recipes.foundry.casing;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedShaftBlock;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** Create's Encased Shaft under the Cast Iron Casing, with its own block entity type (like the Steel one). */
public class CastIronEncasedShaftBlock extends EncasedShaftBlock {

    public CastIronEncasedShaftBlock(Properties properties) {
        super(properties, CastIronCasing.CAST_IRON_CASING::get);
    }

    @Override
    public BlockEntityType<? extends KineticBlockEntity> getBlockEntityType() {
        return CastIronCasing.CAST_IRON_ENCASED_SHAFT_BE.get();
    }
}
