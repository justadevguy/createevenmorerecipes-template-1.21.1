package com.more_recipes.even_more_recipes.kinetic;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedShaftBlock;

import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Create's Encased Shaft under the Steel Casing. A subclass with its own block entity type: Create's
 * {@code getBlockEntityType} names its own type, and the distinct type keeps the renderer and visual ours.
 * Wrenching (sneak) turns it back into a plain Shaft, as Create's does.
 */
public class SteelEncasedShaftBlock extends EncasedShaftBlock {

    public SteelEncasedShaftBlock(Properties properties) {
        super(properties, KineticTier.STEEL_CASING::get);
    }

    @Override
    public BlockEntityType<? extends KineticBlockEntity> getBlockEntityType() {
        return KineticTier.STEEL_ENCASED_SHAFT_BE.get();
    }
}
