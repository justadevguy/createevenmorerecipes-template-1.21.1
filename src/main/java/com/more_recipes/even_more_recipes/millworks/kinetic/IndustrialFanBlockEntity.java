package com.more_recipes.even_more_recipes.millworks.kinetic;

import com.simibubi.create.content.kinetics.fan.EncasedFanBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Encased Fan with {@value IndustrialFans#RANGE_PERCENT} percent of the range. */
public class IndustrialFanBlockEntity extends EncasedFanBlockEntity {

    public IndustrialFanBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public float getMaxDistance() {
        return super.getMaxDistance() * IndustrialFans.RANGE_PERCENT / 100f;
    }
}
