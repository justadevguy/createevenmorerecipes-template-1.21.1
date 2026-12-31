package com.more_recipes.even_more_recipes.travel.zip;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** A plain kinetic consumer; {@link CableRoute#winchSpeed} reads its speed. */
public class CableWinchBlockEntity extends KineticBlockEntity {

    public static final float MIN_RPM = 16;
    public static final float RPM_PER_SPEED = 64;

    public CableWinchBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }
}
