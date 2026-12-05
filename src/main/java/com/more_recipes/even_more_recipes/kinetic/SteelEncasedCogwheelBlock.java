package com.more_recipes.even_more_recipes.kinetic;

import com.simibubi.create.content.kinetics.simpleRelays.SimpleKineticBlockEntity;
import com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedCogwheelBlock;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** Create's Encased Cogwheel / Large Cogwheel under the Steel Casing, with its own block entity types. */
public class SteelEncasedCogwheelBlock extends EncasedCogwheelBlock {

    public SteelEncasedCogwheelBlock(Properties properties, boolean large) {
        super(properties, large, KineticTier.STEEL_CASING::get);
    }

    @Override
    public BlockEntityType<? extends SimpleKineticBlockEntity> getBlockEntityType() {
        return isLarge ? KineticTier.STEEL_ENCASED_LARGE_COGWHEEL_BE.get() : KineticTier.STEEL_ENCASED_COGWHEEL_BE.get();
    }
}
