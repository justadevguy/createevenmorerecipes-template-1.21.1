package com.more_recipes.even_more_recipes.workshop.gravel;

import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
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

/** Click with material to store it, with an empty hand to take a stack (sneaking: read the count). */
public class GravelBinBlock extends Block implements IBE<GravelBinBlockEntity> {

    public GravelBinBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        GravelBinBlockEntity bin = getBlockEntity(level, pos);
        if (bin == null || !stack.is(GravelSupply.BIN_CONTENTS))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide) {
            bin.deposit(stack);
            tell(bin, player);
        }
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        GravelBinBlockEntity bin = getBlockEntity(level, pos);
        if (bin == null)
            return InteractionResult.PASS;
        if (!level.isClientSide) {
            if (!player.isShiftKeyDown())
                bin.take(player);
            tell(bin, player);
        }
        return InteractionResult.SUCCESS;
    }

    private static void tell(GravelBinBlockEntity bin, Player player) {
        ItemStack held = bin.held();
        player.displayClientMessage(held.isEmpty()
            ? Component.translatable("createevenmorerecipes.gravel_bin.empty")
            : Component.translatable("createevenmorerecipes.gravel_bin.holds", bin.count(), held.getHoverName()), true);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        GravelBinBlockEntity bin = getBlockEntity(level, pos);
        if (bin == null || bin.count() == 0)
            return 0;
        return 1 + bin.count() * 14 / (GravelBinBlockEntity.SLOTS * 64);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        IBE.onRemove(state, level, pos, newState);
    }

    @Override
    public Class<GravelBinBlockEntity> getBlockEntityClass() {
        return GravelBinBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends GravelBinBlockEntity> getBlockEntityType() {
        return GravelSupply.BIN_BE.get();
    }
}
