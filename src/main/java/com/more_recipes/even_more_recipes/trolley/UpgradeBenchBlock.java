package com.more_recipes.even_more_recipes.trolley;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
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
 * The Upgrade Bench: a station in the middle of a line, against an inventory of trolley upgrades (same facing and wrench
 * toggle as the Loading Station). In Install mode (the Load state) it puts upgrades from the inventory on the trolleys that
 * lack them, in Remove mode (Unload) it takes them off into the inventory. Click with an Upgrade Template to put it in.
 */
public class UpgradeBenchBlock extends LoadingStationBlock {

    public UpgradeBenchBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (!(stack.getItem() instanceof UpgradeTemplateItem))
            return super.useItemOn(stack, state, level, pos, player, hand, hit);
        if (level.isClientSide)
            return ItemInteractionResult.SUCCESS;
        if (!(level.getBlockEntity(pos) instanceof UpgradeBenchBlockEntity bench))
            return ItemInteractionResult.FAIL;
        player.setItemInHand(hand, bench.swapTemplate(stack.copy()));
        level.playSound(null, pos, SoundEvents.BOOK_PAGE_TURN, SoundSource.BLOCKS, 0.8f, 1.0f);
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.isShiftKeyDown() || !player.getMainHandItem().isEmpty()
            || !(level.getBlockEntity(pos) instanceof UpgradeBenchBlockEntity bench) || bench.template().isEmpty())
            return super.useWithoutItem(state, level, pos, player, hit);
        if (!level.isClientSide)
            player.getInventory().placeItemBackInInventory(bench.swapTemplate(ItemStack.EMPTY));
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public BlockEntityType<? extends LoadingStationBlockEntity> getBlockEntityType() {
        return Trolleys.UPGRADE_BENCH_BE.get();
    }
}
