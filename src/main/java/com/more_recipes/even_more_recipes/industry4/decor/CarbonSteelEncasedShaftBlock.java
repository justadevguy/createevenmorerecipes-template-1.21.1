package com.more_recipes.even_more_recipes.industry4.decor;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedShaftBlock;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** Create's Encased Shaft under the Carbon Steel Casing, with its own block entity type. */
public class CarbonSteelEncasedShaftBlock extends EncasedShaftBlock {

    public CarbonSteelEncasedShaftBlock(Properties properties) {
        super(properties, CarbonSteelDecor.CARBON_STEEL_CASING::get);
    }

    @Override
    public BlockEntityType<? extends KineticBlockEntity> getBlockEntityType() {
        return CarbonSteelDecor.CARBON_STEEL_ENCASED_SHAFT_BE.get();
    }
}
