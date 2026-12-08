package com.more_recipes.even_more_recipes.fluids.crude;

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

/** The Wellhead: an 8000 mB output tank (drain only) and a 2000 mB Drilling Mud tank (fill only). Pumpjacks sit on top. */
public class WellheadBlock extends Block implements IBE<WellheadBlockEntity> {

    public WellheadBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (stack.isEmpty())
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (FluidUtil.interactWithFluidHandler(player, hand, level, pos, hit.getDirection()))
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    public Class<WellheadBlockEntity> getBlockEntityClass() {
        return WellheadBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends WellheadBlockEntity> getBlockEntityType() {
        return CrudeWorks.WELLHEAD_BE.get();
    }
}
