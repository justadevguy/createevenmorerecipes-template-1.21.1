package com.more_recipes.even_more_recipes.oilworks.vacuum;

import com.simibubi.create.content.kinetics.base.KineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;

/**
 * The Vacuum Pump: a kinetic block turned by a shaft from below (like the Item Vacuums). It must stand beside a
 * Vacuum Segment and turn at {@value VacuumPumpBlockEntity#MIN_RPM} RPM or more to hold the tower under vacuum.
 */
public class VacuumPumpBlock extends KineticBlock implements IBE<VacuumPumpBlockEntity> {

    public VacuumPumpBlock(Properties properties) {
        super(properties);
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face == Direction.DOWN;
    }

    @Override
    public Axis getRotationAxis(BlockState state) {
        return Axis.Y;
    }

    @Override
    public Class<VacuumPumpBlockEntity> getBlockEntityClass() {
        return VacuumPumpBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends VacuumPumpBlockEntity> getBlockEntityType() {
        return Vacuums.PUMP_BE.get();
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
