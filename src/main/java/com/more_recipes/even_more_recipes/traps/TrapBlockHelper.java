package com.more_recipes.even_more_recipes.traps;

import javax.annotation.Nullable;

import com.more_recipes.even_more_recipes.traps.TrapOwnership.TrapFilterMode;
import com.simibubi.create.AllItems;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * Shared helper for trap blocks to avoid duplicating ownership, Wrench filter cycling, and Executioner module logic.
 */
public final class TrapBlockHelper {

    private TrapBlockHelper() {}

    public static void onTrapPlaced(Level level, BlockPos pos, @Nullable LivingEntity placer) {
        if (!level.isClientSide && placer != null && level.getBlockEntity(pos) instanceof TrapOwnerBlockEntity be) {
            be.setOwner(placer.getUUID());
        }
    }

    public static boolean shouldTrigger(Level level, BlockPos pos, Entity entity) {
        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof TrapOwnerBlockEntity ownerBe) {
            return TrapOwnership.shouldTarget(level, ownerBe.getFilterMode(), ownerBe.getOwner(), entity);
        }
        return TrapOwnership.shouldTarget(level, TrapFilterMode.HOSTILES_ONLY, null, entity);
    }

    public static boolean isExecutioner(Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof TrapOwnerBlockEntity be && be.isExecutioner();
    }

    public static ItemInteractionResult handleCommonUse(Level level, BlockPos pos, Player player,
                                                      ItemStack stack, @Nullable TrapTier tier) {
        if (!(level.getBlockEntity(pos) instanceof TrapOwnerBlockEntity be)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (AllItems.WRENCH.isIn(stack)) {
            if (!level.isClientSide) {
                be.cycleFilterMode();
                player.displayClientMessage(
                        Component.translatable("createevenmorerecipes.traps.mode." + be.getFilterMode().id), true);
                level.playSound(null, pos, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.5f, 1.2f);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        if (stack.is(Traps.EXECUTIONER_MODULE.get())) {
            if (tier != null && tier.isPlayerKillByDefault()) {
                if (!level.isClientSide) {
                    player.displayClientMessage(
                            Component.translatable("createevenmorerecipes.traps.executioner_redundant"), true);
                }
                return ItemInteractionResult.sidedSuccess(level.isClientSide);
            }
            if (!level.isClientSide && be.installExecutioner()) {
                if (!player.isCreative()) {
                    stack.shrink(1);
                }
                level.playSound(null, pos, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.5f, 1.4f);
                player.displayClientMessage(
                        Component.translatable("createevenmorerecipes.traps.executioner_installed"), true);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }
}
