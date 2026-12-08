package com.more_recipes.even_more_recipes.millworks.instruments;

import com.simibubi.create.content.kinetics.crank.HandCrankBlock;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** The Bronze Handwheel: a Hand Crank with a wheel, same 32 RPM, 4x the stress capacity. Own block entity type. */
public class BronzeHandwheelBlock extends HandCrankBlock {

    public BronzeHandwheelBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntityType<? extends com.simibubi.create.content.kinetics.crank.HandCrankBlockEntity> getBlockEntityType() {
        return MillInstruments.BRONZE_HANDWHEEL_BE.get();
    }
}
