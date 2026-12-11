package com.more_recipes.even_more_recipes.traps.tools;

import com.more_recipes.even_more_recipes.traps.TrapTier;
import com.more_recipes.even_more_recipes.traps.blocks.DisarmableTrap;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Counterplay tool that safely disarms mines/bear traps and harvests barbed wire without triggering them.
 */
public class WireCuttersItem extends Item {

    public final TrapTier tier;

    public WireCuttersItem(TrapTier tier, Properties properties) {
        super(properties);
        this.tier = tier;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        Player player = context.getPlayer();
        ItemStack stack = context.getItemInHand();

        if (state.getBlock() instanceof DisarmableTrap disarmable) {
            if (!level.isClientSide && disarmable.disarmWithCutters(state, level, pos, player)) {
                level.playSound(null, pos, SoundEvents.SHEEP_SHEAR, SoundSource.PLAYERS, 0.8f, 1.2f);
                if (player != null) {
                    EquipmentSlot slot = context.getHand() == net.minecraft.world.InteractionHand.MAIN_HAND
                            ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
                    stack.hurtAndBreak(1, player, slot);
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        if (state.getBlock() instanceof com.more_recipes.even_more_recipes.traps.blocks.BarbedWireBlock
                || state.getBlock() instanceof com.more_recipes.even_more_recipes.traps.blocks.ConcertinaWireBlock) {
            if (!level.isClientSide) {
                level.destroyBlock(pos, true, player);
                level.playSound(null, pos, SoundEvents.SHEEP_SHEAR, SoundSource.PLAYERS, 0.8f, 1.0f);
                if (player != null) {
                    EquipmentSlot slot = context.getHand() == net.minecraft.world.InteractionHand.MAIN_HAND
                            ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
                    stack.hurtAndBreak(1, player, slot);
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        return InteractionResult.PASS;
    }

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        Block block = state.getBlock();
        if (block instanceof com.more_recipes.even_more_recipes.traps.blocks.BarbedWireBlock
                || block instanceof com.more_recipes.even_more_recipes.traps.blocks.ConcertinaWireBlock) {
            return 8.0f + tier.grade * 2.0f;
        }
        return super.getDestroySpeed(stack, state);
    }
}
