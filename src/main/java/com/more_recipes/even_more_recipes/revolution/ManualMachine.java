package com.more_recipes.even_more_recipes.revolution;

import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * A machine block entity a player feeds by right-clicking with an item ({@link #insertFromPlayer}) and empties with
 * an empty-hand click ({@link #extractToPlayer}). The block-side click handling is shared here, so each block only
 * forwards to {@link #insert} / {@link #extract} (or extends {@link ManualMachineBlock}).
 */
public interface ManualMachine {

    void insertFromPlayer(Player player, InteractionHand hand, ItemStack stack);

    /** Empty-hand click; machines with nothing to hand out (the Producer Gasifier) keep this no-op. */
    default void extractToPlayer(Player player) {
    }

    /** {@code useItemOn} body: an empty hand falls through, the server inserts the held stack. */
    static <BE extends BlockEntity & ManualMachine> ItemInteractionResult insert(IBE<BE> block, ItemStack stack, Level level,
                                                                               BlockPos pos, Player player, InteractionHand hand) {
        if (stack.isEmpty()) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (level.isClientSide) {
            return ItemInteractionResult.SUCCESS;
        }
        block.withBlockEntityDo(level, pos, be -> be.insertFromPlayer(player, hand, stack));
        return ItemInteractionResult.SUCCESS;
    }

    /** {@code useWithoutItem} body: the server hands the output to the player. */
    static <BE extends BlockEntity & ManualMachine> InteractionResult extract(IBE<BE> block, Level level, BlockPos pos,
                                                                              Player player) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        block.withBlockEntityDo(level, pos, be -> be.extractToPlayer(player));
        return InteractionResult.SUCCESS;
    }
}
