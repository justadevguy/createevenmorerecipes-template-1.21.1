package com.more_recipes.even_more_recipes.trolley;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * The Demand Station: a Loading Station (same facing, Load / Unload wrench toggle) that asks the line's Dispatch
 * Controller for a trolley. An empty-hand click steps the amount that triggers a request, a Priority Tag sets how
 * urgent it is, and a filter on top picks the item.
 */
public class DemandStationBlock extends LoadingStationBlock {

    public DemandStationBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (stack.getItem() instanceof PriorityTagItem && level.getBlockEntity(pos) instanceof DemandStationBlockEntity station) {
            if (!level.isClientSide)
                player.displayClientMessage(PriorityTagItem.describe(station.setPriority(PriorityTagItem.levelOf(stack))), true);
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty() || !(level.getBlockEntity(pos) instanceof DemandStationBlockEntity station))
            return InteractionResult.PASS;
        if (!level.isClientSide)
            player.displayClientMessage(Component.translatable("createevenmorerecipes.trolley.demand.amount",
                station.stepThreshold()), true);
        return InteractionResult.SUCCESS;
    }

    @Override
    public BlockEntityType<? extends LoadingStationBlockEntity> getBlockEntityType() {
        return Trolleys.DEMAND_BE.get();
    }
}
