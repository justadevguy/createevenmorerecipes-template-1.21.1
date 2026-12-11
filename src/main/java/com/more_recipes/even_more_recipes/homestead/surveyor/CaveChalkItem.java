package com.more_recipes.even_more_recipes.homestead.surveyor;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

public class CaveChalkItem extends Item {

    public CaveChalkItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos placePos = context.getClickedPos().relative(context.getClickedFace());
        if (!level.getBlockState(placePos).canBeReplaced()) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            level.setBlock(placePos, HomesteadSurveyor.CAVE_CHALK_BLOCK.get().defaultBlockState()
                .setValue(CaveChalkBlock.FACING, context.getClickedFace()), 3);
            level.playSound(null, placePos, SoundEvents.STONE_PLACE, SoundSource.BLOCKS, 0.5f, 1.5f);
            if (context.getPlayer() != null && !context.getPlayer().isCreative()) {
                context.getItemInHand().hurtAndBreak(1, context.getPlayer(), EquipmentSlot.MAINHAND);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
