package com.more_recipes.even_more_recipes.compressed_packager;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Packager Drive: a stress consumer ({@link PackagerDriveBlock#STRESS_IMPACT} SU per RPM, registered in
 * commonSetup) whose speed sets how fast the Compressed Packager it faces works.
 */
public class PackagerDriveBlockEntity extends KineticBlockEntity {

    /** RPM per extra 1x of packager speed: 32 RPM = 2x, 128 RPM = 5x, 256 RPM = 9x. */
    public static final float RPM_PER_STEP = 32;

    public PackagerDriveBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** 1 + |RPM| / 32. getSpeed() is 0 while the network is overstressed, so that falls back to Create's speed. */
    public float speedMultiplier() {
        return 1 + Math.abs(getSpeed()) / RPM_PER_STEP;
    }
}
