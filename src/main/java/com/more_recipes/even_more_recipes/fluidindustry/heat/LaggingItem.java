package com.more_recipes.even_more_recipes.fluidindustry.heat;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.state.BlockState;

/** Slag Wool Lagging: used on a Thermal Oil Heater or Heat Jacket, wraps it. Breaking the block gives it back. */
public class LaggingItem extends Item {

    public LaggingItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        var level = context.getLevel();
        BlockState state = level.getBlockState(context.getClickedPos());
        if (!(state.getBlock() instanceof LoopBlock) || state.getValue(LoopBlock.LAGGED))
            return InteractionResult.PASS;
        if (!level.isClientSide) {
            level.setBlock(context.getClickedPos(), state.setValue(LoopBlock.LAGGED, true), 3);
            level.playSound(null, context.getClickedPos(), SoundEvents.WOOL_PLACE, SoundSource.BLOCKS, 1, 1);
            if (context.getPlayer() == null || !context.getPlayer().isCreative())
                context.getItemInHand().shrink(1);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
