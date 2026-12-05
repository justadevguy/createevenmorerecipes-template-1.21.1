package com.more_recipes.even_more_recipes.kinetic.bearing;

import com.more_recipes.even_more_recipes.kinetic.heat.KineticHeat;
import com.simibubi.create.content.contraptions.bearing.MechanicalBearingBlock;
import com.simibubi.create.content.contraptions.bearing.MechanicalBearingBlockEntity;

import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Create's Mechanical Bearing that turns its contraption {@value SteelMechanicalBearingBlockEntity#SPEED_MULTIPLIER}x
 * as fast for the same RPM (and takes that much more stress). Everything else, assembly, the rotation modes and the
 * stabilised sub-contraptions, is Create's own under our block entity type.
 */
public class SteelMechanicalBearingBlock extends MechanicalBearingBlock {

    public SteelMechanicalBearingBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntityType<? extends MechanicalBearingBlockEntity> getBlockEntityType() {
        return KineticHeat.STEEL_MECHANICAL_BEARING_BE.get();
    }
}
