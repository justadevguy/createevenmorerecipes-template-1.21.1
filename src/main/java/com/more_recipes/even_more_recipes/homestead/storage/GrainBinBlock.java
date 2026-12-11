package com.more_recipes.even_more_recipes.homestead.storage;

import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class GrainBinBlock extends Block implements IBE<GrainBinBlockEntity> {

    public GrainBinBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof GrainBinBlockEntity be)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!level.isClientSide) {
            if (stack.isEmpty()) {
                ItemStack out = be.extractStack(player.isShiftKeyDown() ? 1 : 64);
                if (!out.isEmpty()) {
                    player.getInventory().placeItemBackInInventory(out);
                }
            } else {
                ItemStack rem = be.handler().insertItem(0, stack.copy(), false);
                if (!player.isCreative()) {
                    player.setItemInHand(hand, rem);
                }
            }
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof GrainBinBlockEntity be) {
            be.dropAll(level, pos);
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    public Class<GrainBinBlockEntity> getBlockEntityClass() {
        return GrainBinBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends GrainBinBlockEntity> getBlockEntityType() {
        return HomesteadStorage.GRAIN_BIN_BE.get();
    }
}
