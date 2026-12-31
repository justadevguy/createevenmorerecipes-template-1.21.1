package com.more_recipes.even_more_recipes.travel.water;

import com.simibubi.create.content.kinetics.base.KineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** The floor of a lock chamber, driven from below: it fills the chamber when powered by redstone and drains it when not. */
public class LockPumpBlock extends KineticBlock implements IBE<LockPumpBlockEntity> {

    public LockPumpBlock(Properties properties) {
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
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
        BlockHitResult hit) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof LockPumpBlockEntity pump)
            player.displayClientMessage(Component.translatable(Waterways.TEXT + "lock_height", pump.cycleHeight()), true);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public Class<LockPumpBlockEntity> getBlockEntityClass() {
        return LockPumpBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends LockPumpBlockEntity> getBlockEntityType() {
        return Waterways.PUMP_BE.get();
    }
}
