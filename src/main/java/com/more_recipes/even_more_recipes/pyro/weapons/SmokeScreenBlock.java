package com.more_recipes.even_more_recipes.pyro.weapons;

import com.simibubi.create.content.equipment.wrench.IWrenchable;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** While it has a redstone signal and fuel, billows smoke (see {@link SmokeScreenBlockEntity}). Right-click feeds it. */
public class SmokeScreenBlock extends Block implements EntityBlock, IWrenchable {

    public SmokeScreenBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SmokeScreenBlockEntity(PyroWeapons.SMOKE_SCREEN_BE.get(), pos, state);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        if (!level.isClientSide && !oldState.is(this))
            level.scheduleTick(pos, this, SmokeScreenBlockEntity.INTERVAL);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (level.getBlockEntity(pos) instanceof SmokeScreenBlockEntity be)
            be.puff(level);
        level.scheduleTick(pos, this, SmokeScreenBlockEntity.INTERVAL);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof SmokeScreenBlockEntity be) || SmokeScreenBlockEntity.smokeTicks(stack) == 0)
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide) {
            ItemStack left = be.items.insertItem(0, stack.copy(), false);
            if (!player.isCreative())
                player.setItemInHand(hand, left);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        if (!(level.getBlockEntity(pos) instanceof SmokeScreenBlockEntity be))
            return 0;
        ItemStack fuel = be.items.getStackInSlot(0);
        return fuel.isEmpty() ? 0 : 1 + 14 * fuel.getCount() / fuel.getMaxStackSize();
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof SmokeScreenBlockEntity be)
            Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), be.items.getStackInSlot(0));
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
