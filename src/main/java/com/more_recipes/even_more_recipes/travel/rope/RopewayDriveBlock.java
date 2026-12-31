package com.more_recipes.even_more_recipes.travel.rope;

import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** The Ropeway Drive Station: beside the end Support Tower of a line, it keeps the hung carriers moving. */
public class RopewayDriveBlock extends HorizontalKineticBlock implements IBE<RopewayDriveBlockEntity> {

    public RopewayDriveBlock(Properties properties) {
        super(properties);
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return state.getValue(HORIZONTAL_FACING).getAxis();
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face.getAxis() == getRotationAxis(state);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
            InteractionHand hand, BlockHitResult hit) {
        if (stack.getItem() instanceof CarrierItem) {
            if (!level.isClientSide && level.getBlockEntity(pos) instanceof RopewayDriveBlockEntity station)
                station.hang(stack, player);
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return stack.isEmpty() ? ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
            : ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof RopewayDriveBlockEntity station))
            return InteractionResult.PASS;
        if (!level.isClientSide) {
            if (player.isShiftKeyDown())
                station.takeDown(player);
            else
                station.requestBoarding(player);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public Class<RopewayDriveBlockEntity> getBlockEntityClass() {
        return RopewayDriveBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends RopewayDriveBlockEntity> getBlockEntityType() {
        return Ropeways.DRIVE_BE.get();
    }
}
