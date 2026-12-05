package com.more_recipes.even_more_recipes.workshop.trip_hammer;

import com.simibubi.create.content.logistics.depot.DepotBlock;
import com.simibubi.create.content.logistics.depot.DepotBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * The Trip Anvil on its own: Create's Depot (same behaviours, so hands, funnels, chutes, belts and Mechanical Arms use
 * it like a Depot) under its own block entity ({@link TripAnvilBlockEntity}, which adds the Books slot). A Trip Hammer
 * two blocks above works whatever it holds; a plain Depot (or vanilla anvil) under a Trip Hammer does nothing.
 * <p>
 * Books: a click on a side face with plain Books puts them in the Books slot; an empty-hand sneak-click on any face
 * takes them back (on the top face the depot's own pick-up follows). The top face is the depot's: a Book clicked there
 * is placed as the held item.
 */
public class TripAnvilBlock extends DepotBlock {

    public TripAnvilBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntityType<? extends DepotBlockEntity> getBlockEntityType() {
        return TripHammers.TRIP_ANVIL_BE.get();
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hitResult) {
        Direction face = hitResult.getDirection();
        if (level.getBlockEntity(pos) instanceof TripAnvilBlockEntity anvil) {
            if (face != Direction.UP && TripAnvilBlockEntity.isBook(stack) && !player.isShiftKeyDown()) {
                if (level.isClientSide)
                    return ItemInteractionResult.SUCCESS;
                ItemStack remainder = anvil.insertBooks(stack.copy(), false);
                if (remainder.getCount() != stack.getCount()) {
                    if (!player.isCreative())
                        player.setItemInHand(hand, remainder);
                    level.playSound(null, pos, SoundEvents.BOOK_PAGE_TURN, SoundSource.BLOCKS, .6f, 1f);
                }
                return ItemInteractionResult.SUCCESS;
            }
            if (stack.isEmpty() && player.isShiftKeyDown() && !anvil.books().getStackInSlot(0).isEmpty()) {
                if (level.isClientSide)
                    return ItemInteractionResult.SUCCESS;
                ItemStack books = anvil.books().extractItem(0, TripAnvilBlockEntity.BOOK_LIMIT, false);
                player.getInventory().placeItemBackInInventory(books);
                level.playSound(null, pos, SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, .6f, .8f);
                if (face != Direction.UP)
                    return ItemInteractionResult.SUCCESS;
            }
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }
}
