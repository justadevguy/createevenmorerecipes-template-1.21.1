package com.more_recipes.even_more_recipes.culinary.boba;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.culinary.parlour.ShelfBlock;
import com.more_recipes.even_more_recipes.culinary.parlour.ShelfBlockEntity;
import com.more_recipes.even_more_recipes.fluids2.drinks.Fluids2Drinks;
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
 * Builds milk teas by hand. Slot 0 is a Tea Cup, 1 the tea, 2 the milk, 3 and 4 toppings, 5 a sweetener. Right click adds the held
 * part; an empty hand serves a drink that has tea and milk, otherwise (or sneaking) takes back the last part. The mugs and
 * buckets come back when the drink is served.
 */
public class MilkTeaBarBlock extends ShelfBlock {

    private static final int TEA = 1, MILK = 2, SWEET = 5;

    public MilkTeaBarBlock(Properties properties, VoxelShape shape) {
        super(properties, 6, 1, shape, (inv, stack) -> isPart(stack));
    }

    private static boolean isPart(ItemStack stack) {
        return stack.is(Boba.TEA_CUP_TAG) || stack.is(Boba.TEAS) || stack.is(Boba.MILKS) || stack.is(Boba.PEARLS)
            || stack.is(Boba.SWEETENERS);
    }

    /** Everything needs a cup; the toppings need tea in it. */
    @Override
    public boolean accepts(IItemHandler inv, int slot, ItemStack stack) {
        if (slot == 0)
            return stack.is(Boba.TEA_CUP_TAG);
        if (inv.getStackInSlot(0).isEmpty())
            return false;
        return switch (slot) {
            case TEA -> stack.is(Boba.TEAS);
            case MILK -> stack.is(Boba.MILKS);
            case SWEET -> stack.is(Boba.SWEETENERS);
            default -> stack.is(Boba.PEARLS) && !inv.getStackInSlot(TEA).isEmpty();
        };
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof ShelfBlockEntity be) || !isPart(stack))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide) {
            ItemStack left = ItemHandlerHelper.insertItem(be.handler(), stack.copyWithCount(1), false);
            if (left.isEmpty()) {
                level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 0.7f, 1.2f);
                if (!player.getAbilities().instabuild)
                    stack.shrink(1);
            } else
                player.displayClientMessage(Component.translatable("createevenmorerecipes.milk_tea.no_room"), true);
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
        if (player.isSecondaryUseActive() || inv.getStackInSlot(TEA).isEmpty() || inv.getStackInSlot(MILK).isEmpty()) {
            takeLast(be, player, 1);
            return InteractionResult.CONSUME;
        }
        List<ItemStack> parts = new ArrayList<>();
        inv.extractItem(0, 1, false);
        for (int i = 1; i < inv.getSlots(); i++) {
            ItemStack part = inv.extractItem(i, 1, false);
            if (part.isEmpty())
                continue;
            parts.add(part);
            ItemStack back = part.getCraftingRemainingItem();
            if (i == TEA)
                back = Fluids2Drinks.MUG.toStack();
            if (!back.isEmpty())
                ItemHandlerHelper.giveItemToPlayer(player, back);
        }
        ItemHandlerHelper.giveItemToPlayer(player, MilkTeaItem.build(parts));
        level.playSound(null, pos, SoundEvents.BEEHIVE_EXIT, SoundSource.BLOCKS, 0.8f, 1.4f);
        return InteractionResult.CONSUME;
    }
}
