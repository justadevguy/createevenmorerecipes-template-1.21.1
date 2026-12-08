package com.more_recipes.even_more_recipes.quartz.ender;

import com.more_recipes.even_more_recipes.quartz.tuning.TuningCrystals;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * The Ender Receptacle (see {@link EnderReceptacleBlockEntity}). Right-click it with an Ender Tuning Crystal to bind the
 * crystal to it (the crystal stack keeps the position and dimension as {@link Ender#BINDING}); an empty hand takes
 * everything out. Breaking it drops what it holds.
 */
public class EnderReceptacleBlock extends Block implements EntityBlock {

    public EnderReceptacleBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new EnderReceptacleBlockEntity(Ender.RECEPTACLE.type().get(), pos, state);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hitResult) {
        if (!stack.is(TuningCrystals.ENDER.get()))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (level.isClientSide)
            return ItemInteractionResult.SUCCESS;
        EnderBinding binding = new EnderBinding(level.dimension(), pos.immutable());
        if (stack.getCount() == 1) {
            stack.set(Ender.BINDING.get(), binding);
        } else {
            // Only one of a stack is bound; the bound one goes back to the inventory.
            ItemStack bound = stack.split(1);
            bound.set(Ender.BINDING.get(), binding);
            player.getInventory().placeItemBackInInventory(bound);
        }
        player.displayClientMessage(Component.translatable("createevenmorerecipes.quartz.ender.receptacle.bound",
            pos.getX(), pos.getY(), pos.getZ()), true);
        level.playSound(null, pos, SoundEvents.ENDERMAN_TELEPORT, SoundSource.BLOCKS, 0.4f, 1.6f);
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        if (level.getBlockEntity(pos) instanceof EnderReceptacleBlockEntity receptacle)
            receptacle.giveAll(player);
        return InteractionResult.CONSUME;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof EnderReceptacleBlockEntity receptacle) {
            for (int slot = 0; slot < EnderReceptacleBlockEntity.SLOTS; slot++)
                net.minecraft.world.Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                    receptacle.inventory().getStackInSlot(slot));
        }
        super.onRemove(state, level, pos, newState, moved);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof EnderReceptacleBlockEntity receptacle
            ? ItemHandlerHelper.calcRedstoneFromInventory(receptacle.inventory()) : 0;
    }
}
