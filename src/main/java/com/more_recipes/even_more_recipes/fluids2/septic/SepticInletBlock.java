package com.more_recipes.even_more_recipes.fluids2.septic;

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
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;

/** The Septic Inlet: a cast iron funnel that digests waste items (hoppers, belts, funnels or a click) into Sewage. */
public class SepticInletBlock extends Block implements IBE<SepticInletBlockEntity> {

    public SepticInletBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (stack.isEmpty() || !stack.is(Septic.WASTE))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (level.isClientSide)
            return ItemInteractionResult.SUCCESS;
        withBlockEntityDo(level, pos, inlet -> {
            ItemStack rest = inlet.itemHandler().insertItem(0, stack.copy(), false);
            if (!player.getAbilities().instabuild)
                player.setItemInHand(hand, rest);
        });
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        IBE.onRemove(state, level, pos, newState);
    }

    @Override
    public Class<SepticInletBlockEntity> getBlockEntityClass() {
        return SepticInletBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends SepticInletBlockEntity> getBlockEntityType() {
        return Septic.INLET_BE.get();
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
