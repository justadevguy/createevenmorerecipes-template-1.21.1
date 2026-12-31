package com.more_recipes.even_more_recipes.travel.launch;

import com.simibubi.create.content.kinetics.base.KineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** A fan in the floor, driven from below, that carries entities up the column above it. */
public class UpdraftVentBlock extends KineticBlock implements IBE<UpdraftVentBlockEntity> {

    public UpdraftVentBlock(Properties properties) {
        super(properties);
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return Direction.Axis.Y;
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face == Direction.DOWN;
    }

    @Override
    public Class<UpdraftVentBlockEntity> getBlockEntityClass() {
        return UpdraftVentBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends UpdraftVentBlockEntity> getBlockEntityType() {
        return Launchers.VENT_BE.get();
    }
}
