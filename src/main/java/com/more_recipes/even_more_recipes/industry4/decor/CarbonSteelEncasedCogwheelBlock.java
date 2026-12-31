package com.more_recipes.even_more_recipes.industry4.decor;

import com.simibubi.create.content.kinetics.simpleRelays.SimpleKineticBlockEntity;
import com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedCogwheelBlock;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** Create's Encased Cogwheel / Large Cogwheel under the Carbon Steel Casing, with its own block entity types. */
public class CarbonSteelEncasedCogwheelBlock extends EncasedCogwheelBlock {

    public CarbonSteelEncasedCogwheelBlock(Properties properties, boolean large) {
        super(properties, large, CarbonSteelDecor.CARBON_STEEL_CASING::get);
    }

    @Override
    public BlockEntityType<? extends SimpleKineticBlockEntity> getBlockEntityType() {
        return isLarge ? CarbonSteelDecor.CARBON_STEEL_ENCASED_LARGE_COGWHEEL_BE.get()
            : CarbonSteelDecor.CARBON_STEEL_ENCASED_COGWHEEL_BE.get();
    }
}
