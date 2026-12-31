package com.more_recipes.even_more_recipes.trades.water;

import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * The Portcullis Winch (chat 7, Andesite stretch): a kinetic winch above a column of {@link PortcullisGrilleBlock}s. Without a
 * redstone signal it lowers grilles from its own stock, with a signal it hauls them back up into the stock. Its shaft runs the way
 * the gate runs.
 */
public class PortcullisWinchBlock extends HorizontalKineticBlock implements IBE<PortcullisWinchBlockEntity> {

    public PortcullisWinchBlock(Properties properties) {
        super(properties);
    }

    @Override
    public Axis getRotationAxis(BlockState state) {
        return state.getValue(HORIZONTAL_FACING).getAxis();
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face.getAxis() == getRotationAxis(state);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        super.neighborChanged(state, level, pos, block, fromPos, isMoving);
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof PortcullisWinchBlockEntity be)
            be.wake();
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (!stack.is(Waterworks.PORTCULLIS_GRILLE.get().asItem()))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof PortcullisWinchBlockEntity be) {
            int added = be.store(player.isShiftKeyDown() ? stack.getCount() : 1);
            if (!player.getAbilities().instabuild)
                stack.shrink(added);
            player.displayClientMessage(Component.translatable("createevenmorerecipes.portcullis_winch.stock", be.stored(), PortcullisWinchBlockEntity.MAX_STORED), true);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof PortcullisWinchBlockEntity be) {
            if (player.isShiftKeyDown() && be.stored() > 0) {
                be.take(1);
                player.getInventory().placeItemBackInInventory(new ItemStack(Waterworks.PORTCULLIS_GRILLE.get()));
            }
            player.displayClientMessage(Component.translatable("createevenmorerecipes.portcullis_winch.stock", be.stored(), PortcullisWinchBlockEntity.MAX_STORED), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public Class<PortcullisWinchBlockEntity> getBlockEntityClass() {
        return PortcullisWinchBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends PortcullisWinchBlockEntity> getBlockEntityType() {
        return Waterworks.PORTCULLIS_WINCH_BE.get();
    }
}
