package com.more_recipes.even_more_recipes.homestead.mining;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Places a Handcar on rails.
 */
public class HandcarItem extends Item {

    public HandcarItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        if (!state.is(BlockTags.RAILS)) {
            return InteractionResult.FAIL;
        }
        if (!level.isClientSide) {
            HandcarEntity cart = new HandcarEntity(level, pos.getX() + 0.5, pos.getY() + 0.0625, pos.getZ() + 0.5);
            level.addFreshEntity(cart);
            ItemStack stack = context.getItemInHand();
            if (context.getPlayer() == null || !context.getPlayer().isCreative()) {
                stack.shrink(1);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
