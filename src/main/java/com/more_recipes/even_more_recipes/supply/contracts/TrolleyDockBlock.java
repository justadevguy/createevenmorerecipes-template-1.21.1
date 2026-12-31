package com.more_recipes.even_more_recipes.supply.contracts;

import com.more_recipes.even_more_recipes.trolley.LoadingStationBlock;
import com.more_recipes.even_more_recipes.trolley.LoadingStationBlockEntity;
import com.more_recipes.even_more_recipes.trolley.StationMode;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.items.ItemHandlerHelper;

public class TrolleyDockBlock extends LoadingStationBlock {
    public TrolleyDockBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(MODE, StationMode.UNLOAD));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return super.getStateForPlacement(context).setValue(MODE, StationMode.UNLOAD);
    }

    /** It only unloads. */
    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        return InteractionResult.PASS;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (!(stack.getItem() instanceof ContractClipboardItem))
            return super.useItemOn(stack, state, level, pos, player, hand, hit);
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof TrolleyDockBlockEntity be)
            be.bay().insertClipboard(player, stack);
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof TrolleyDockBlockEntity be) {
            if (player.isShiftKeyDown())
                ItemHandlerHelper.giveItemToPlayer(player, be.bay().takeClipboard());
            else {
                ItemStack vouchers = be.bay().takeVouchers(64);
                if (vouchers.isEmpty())
                    be.bay().lines().forEach(player::sendSystemMessage);
                else
                    ItemHandlerHelper.giveItemToPlayer(player, vouchers);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof TrolleyDockBlockEntity be)
            be.bay().empty().forEach(drop -> Block.popResource(level, pos, drop));
        super.onRemove(state, level, pos, newState, moved);
    }

    @Override
    public BlockEntityType<? extends LoadingStationBlockEntity> getBlockEntityType() {
        return Contracts.TROLLEY_DOCK.type();
    }
}
