package com.more_recipes.even_more_recipes.trolley;

import com.more_recipes.even_more_recipes.millworks.pneumatic.AirCompressorBlock;
import com.more_recipes.even_more_recipes.millworks.pneumatic.AirCompressorBlockEntity;
import com.more_recipes.even_more_recipes.millworks.pneumatic.PneumaticBlock;

import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * The Drive Wheel: a kinetic block whose front presses against an Overhead Rail part and drives the trolleys on that
 * line by friction ({@link DriveWheelBlockEntity#provided}). It is an Air Compressor in the engine's eyes, but it powers
 * only the trolley lane, and the compressor never does.
 */
public class DriveWheelBlock extends AirCompressorBlock {

    public DriveWheelBlock(Properties properties) {
        super(properties);
    }

    @Override
    public boolean powersLane(int lane) {
        return lane == PneumaticBlock.TROLLEY_LANE;
    }

    @Override
    public BlockEntityType<? extends AirCompressorBlockEntity> getBlockEntityType() {
        return Trolleys.WHEEL_BE.get();
    }
}
