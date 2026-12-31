package com.more_recipes.even_more_recipes.travel.zip;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Beside a Cable Anchor: sends packages down the line, and takes in the ones that arrive. Redstone holds it. */
public class PackageRunnerBlock extends Block implements IBE<PackageRunnerBlockEntity>, IWrenchable {

    public PackageRunnerBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
            InteractionHand hand, BlockHitResult hit) {
        if (stack.isEmpty())
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!PackageItem.isPackage(stack) || !(level.getBlockEntity(pos) instanceof PackageRunnerBlockEntity runner))
            return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide)
            player.setItemInHand(hand, runner.inventory().insertItem(0, stack, false));
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof PackageRunnerBlockEntity runner))
            return InteractionResult.PASS;
        if (!level.isClientSide) {
            ItemStack taken = runner.inventory().extractItem(1, 1, false);
            if (taken.isEmpty())
                taken = runner.takeOutgoing();
            player.getInventory().placeItemBackInInventory(taken);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        if (!level.isClientSide && !state.is(newState.getBlock())
                && level.getBlockEntity(pos) instanceof PackageRunnerBlockEntity runner)
            for (int slot = 0; slot < 2; slot++)
                popResource(level, pos, runner.inventory().getStackInSlot(slot));
        IBE.onRemove(state, level, pos, newState);
    }

    @Override
    public Class<PackageRunnerBlockEntity> getBlockEntityClass() {
        return PackageRunnerBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends PackageRunnerBlockEntity> getBlockEntityType() {
        return Ziplines.RUNNER_BE.get();
    }
}
