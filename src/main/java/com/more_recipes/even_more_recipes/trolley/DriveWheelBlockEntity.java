package com.more_recipes.even_more_recipes.trolley;

import com.more_recipes.even_more_recipes.millworks.pneumatic.AirCompressorBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Drive Wheel's block entity: the speed it gives its line is {@code |RPM| / 64} blocks per tick (cap 4; the rail
 * tier caps it again, {@link Trolleys#FRONTIER_SPEED} for the Frontier rail), and nothing below {@value #WHEEL_MIN_RPM}
 * RPM. The sync of the line's speed and trolley count for goggles is the Air Compressor's.
 */
public class DriveWheelBlockEntity extends AirCompressorBlockEntity {

    public static final float WHEEL_MIN_RPM = 16;
    public static final float WHEEL_RPM_PER_SPEED = 64;
    public static final float WHEEL_MAX_SPEED = 4;

    public DriveWheelBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected float minRpm() {
        return WHEEL_MIN_RPM;
    }

    @Override
    protected float rpmPerSpeed() {
        return WHEEL_RPM_PER_SPEED;
    }

    @Override
    protected float maxSpeed() {
        return WHEEL_MAX_SPEED;
    }
}
