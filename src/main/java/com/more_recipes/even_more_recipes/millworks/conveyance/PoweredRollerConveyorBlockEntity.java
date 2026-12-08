package com.more_recipes.even_more_recipes.millworks.conveyance;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Holds the rotation of a powered Roller Conveyor (the movement itself is in {@link PoweredRollerConveyorBlock#stepOn}). */
public class PoweredRollerConveyorBlockEntity extends KineticBlockEntity {

    /** Stress per RPM. */
    public static final float STRESS = 1f;

    public PoweredRollerConveyorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }
}
