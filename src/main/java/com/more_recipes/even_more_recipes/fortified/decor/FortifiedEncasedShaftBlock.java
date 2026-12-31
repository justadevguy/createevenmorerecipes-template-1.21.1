package com.more_recipes.even_more_recipes.fortified.decor;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedShaftBlock;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** Create's Encased Shaft under the Fortified Casing, with its own block entity type. */
public class FortifiedEncasedShaftBlock extends EncasedShaftBlock {

    public FortifiedEncasedShaftBlock(Properties properties) {
        super(properties, FortifiedDecor.FORTIFIED_CASING::get);
    }

    @Override
    public BlockEntityType<? extends KineticBlockEntity> getBlockEntityType() {
        return FortifiedDecor.FORTIFIED_ENCASED_SHAFT_BE.get();
    }
}
