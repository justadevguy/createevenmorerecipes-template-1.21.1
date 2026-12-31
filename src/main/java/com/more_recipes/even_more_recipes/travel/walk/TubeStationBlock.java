package com.more_recipes.even_more_recipes.travel.walk;

import com.simibubi.create.content.kinetics.base.KineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Where riders get into and out of the Passenger Tube. Powered by a shaft from below. */
public class TubeStationBlock extends KineticBlock implements IBE<TubeStationBlockEntity> {

    public TubeStationBlock(Properties properties) {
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
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player instanceof ServerPlayer rider && level.getBlockEntity(pos) instanceof TubeStationBlockEntity station) {
            if (player.isShiftKeyDown())
                station.cycle(rider);
            else
                station.depart(rider);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public Class<TubeStationBlockEntity> getBlockEntityClass() {
        return TubeStationBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends TubeStationBlockEntity> getBlockEntityType() {
        return Walks.TUBE_STATION_BE.get();
    }
}
