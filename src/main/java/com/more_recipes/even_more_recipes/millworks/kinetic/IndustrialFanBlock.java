package com.more_recipes.even_more_recipes.millworks.kinetic;

import com.simibubi.create.content.kinetics.fan.EncasedFanBlock;
import com.simibubi.create.content.kinetics.fan.EncasedFanBlockEntity;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** Create's Encased Fan in Steel, under its own block entity type (the Fan Extension and nozzles find it by instanceof). */
public class IndustrialFanBlock extends EncasedFanBlock {

    public IndustrialFanBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntityType<? extends EncasedFanBlockEntity> getBlockEntityType() {
        return MillKinetics.INDUSTRIAL_FAN_BE.get();
    }
}
