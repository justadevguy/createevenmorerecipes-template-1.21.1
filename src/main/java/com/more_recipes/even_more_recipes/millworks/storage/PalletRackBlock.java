package com.more_recipes.even_more_recipes.millworks.storage;

import com.more_recipes.even_more_recipes.util.HorizontalFacingBlock;
import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/** Steel shelving with 4 slots (2 shelves x 2 stacks). Click with an item to store, click with an empty hand to take. */
public class PalletRackBlock extends HorizontalFacingBlock implements EntityBlock {


    public PalletRackBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    @Nullable
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new PalletRackBlockEntity(MillStorage.PALLET_RACK_BE.get(), pos, state);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (stack.isEmpty() || !(level.getBlockEntity(pos) instanceof PalletRackBlockEntity be))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (level.isClientSide)
            return ItemInteractionResult.SUCCESS;
        ItemStack remainder = ItemHandlerHelper.insertItem(be.handler(), stack.copy(), false);
        if (remainder.getCount() == stack.getCount())
            return ItemInteractionResult.CONSUME;
        if (!player.isCreative())
            player.setItemInHand(hand, remainder);
        return ItemInteractionResult.CONSUME;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        if (!(level.getBlockEntity(pos) instanceof PalletRackBlockEntity be))
            return InteractionResult.PASS;
        for (int i = MillStorage.RACK_SLOTS - 1; i >= 0; i--) {
            ItemStack inSlot = be.handler().getStackInSlot(i);
            if (inSlot.isEmpty())
                continue;
            ItemStack taken = be.handler().extractItem(i, player.isShiftKeyDown() ? 1 : inSlot.getMaxStackSize(), false);
            ItemHandlerHelper.giveItemToPlayer(player, taken);
            return InteractionResult.CONSUME;
        }
        return InteractionResult.CONSUME;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof PalletRackBlockEntity be)
            for (int i = 0; i < MillStorage.RACK_SLOTS; i++)
                Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), be.handler().getStackInSlot(i));
        super.onRemove(state, level, pos, newState, moving);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof PalletRackBlockEntity be
            ? ItemHandlerHelper.calcRedstoneFromInventory(be.handler()) : 0;
    }
}
