package com.more_recipes.even_more_recipes.fortified.decor;

import com.simibubi.create.content.kinetics.simpleRelays.SimpleKineticBlockEntity;
import com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedCogwheelBlock;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** Create's Encased Cogwheel / Large Cogwheel under the Fortified Casing, with its own block entity types. */
public class FortifiedEncasedCogwheelBlock extends EncasedCogwheelBlock {

    public FortifiedEncasedCogwheelBlock(Properties properties, boolean large) {
        super(properties, large, FortifiedDecor.FORTIFIED_CASING::get);
    }

    @Override
    public BlockEntityType<? extends SimpleKineticBlockEntity> getBlockEntityType() {
        return isLarge ? FortifiedDecor.FORTIFIED_ENCASED_LARGE_COGWHEEL_BE.get()
            : FortifiedDecor.FORTIFIED_ENCASED_COGWHEEL_BE.get();
    }
}
