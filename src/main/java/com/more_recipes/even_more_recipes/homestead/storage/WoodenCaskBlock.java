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
import net.neoforged.neoforge.fluids.FluidUtil;

public class WoodenCaskBlock extends Block implements IBE<WoodenCaskBlockEntity> {

    public WoodenCaskBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (level.getBlockEntity(pos) instanceof WoodenCaskBlockEntity be) {
            if (FluidUtil.interactWithFluidHandler(player, hand, be.tank())) {
                return ItemInteractionResult.sidedSuccess(level.isClientSide);
            }
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    public Class<WoodenCaskBlockEntity> getBlockEntityClass() {
        return WoodenCaskBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends WoodenCaskBlockEntity> getBlockEntityType() {
        return HomesteadStorage.WOODEN_CASK_BE.get();
    }
}
