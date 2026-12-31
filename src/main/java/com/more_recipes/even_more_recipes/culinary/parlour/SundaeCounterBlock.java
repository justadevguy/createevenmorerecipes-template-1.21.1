package com.more_recipes.even_more_recipes.culinary.parlour;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * Builds sundaes by hand. Slot 0 is the vessel (a Sundae Glass, or a Banana for a banana split), slots 1-3 the scoops, slots 4-6
 * the toppings. Right click adds the held part; an empty hand serves a finished sundae, otherwise (or sneaking) takes back the
 * last part. A banana split needs all three scoops.
 */
public class SundaeCounterBlock extends ShelfBlock {

    public static final int SCOOP_SLOT = 1, TOPPING_SLOT = 4, SLOTS = 7;

    public SundaeCounterBlock(Properties properties, VoxelShape shape) {
        super(properties, SLOTS, 1, shape, SundaeCounterBlock::isPart);
    }

    private static boolean isPart(IItemHandler inv, ItemStack stack) {
        return stack.is(Parlour.SUNDAE_GLASS.get()) || stack.is(Parlour.BANANA) || stack.is(Parlour.SCOOPS) || stack.is(Parlour.TOPPINGS);
    }

    /** Scoops need a vessel, toppings need a scoop. */
    @Override
    public boolean accepts(IItemHandler inv, int slot, ItemStack stack) {
        if (slot == 0)
            return stack.is(Parlour.SUNDAE_GLASS.get()) || stack.is(Parlour.BANANA);
        if (slot < TOPPING_SLOT)
            return !inv.getStackInSlot(0).isEmpty() && stack.is(Parlour.SCOOPS);
        return !inv.getStackInSlot(SCOOP_SLOT).isEmpty() && stack.is(Parlour.TOPPINGS);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof ShelfBlockEntity be) || !isPart(be.handler(), stack))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide) {
            ItemStack left = ItemHandlerHelper.insertItem(be.handler(), stack.copyWithCount(1), false);
            if (left.isEmpty()) {
                level.playSound(null, pos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 0.7f, 1.2f);
                if (!player.getAbilities().instabuild)
                    stack.shrink(1);
            } else
                player.displayClientMessage(Component.translatable("createevenmorerecipes.sundae.no_room"), true);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        if (!(level.getBlockEntity(pos) instanceof ShelfBlockEntity be))
            return InteractionResult.PASS;
        IItemHandler inv = be.handler();
        boolean split = inv.getStackInSlot(0).is(Parlour.BANANA);
        boolean ready = !inv.getStackInSlot(split ? TOPPING_SLOT - 1 : SCOOP_SLOT).isEmpty();
        if (player.isSecondaryUseActive() || !ready) {
            if (split && !player.isSecondaryUseActive())
                player.displayClientMessage(Component.translatable("createevenmorerecipes.sundae.split_needs"), true);
            takeLast(be, player, 1);
            return InteractionResult.CONSUME;
        }
        List<ItemStack> parts = new ArrayList<>();
        for (int i = 0; i < inv.getSlots(); i++) {
            ItemStack part = inv.extractItem(i, 1, false);
            if (!part.isEmpty())
                parts.add(part);
        }
        ItemHandlerHelper.giveItemToPlayer(player, SundaeItem.build(parts));
        level.playSound(null, pos, SoundEvents.BEEHIVE_EXIT, SoundSource.BLOCKS, 0.8f, 1.4f);
        return InteractionResult.CONSUME;
    }
}
