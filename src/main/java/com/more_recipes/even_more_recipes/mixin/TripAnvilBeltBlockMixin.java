package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.workshop.trip_hammer.TripAnvils;
import com.simibubi.create.content.kinetics.belt.BeltBlock;
import com.simibubi.create.content.kinetics.belt.BeltBlockEntity;
import com.simibubi.create.content.kinetics.belt.BeltHelper;
import com.simibubi.create.content.kinetics.belt.BeltSlicer;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Trip Anvils built into belts (see TripAnvils): they drop when their segment is broken, alone or with the rest of
 * the chain, and a wrench click takes one out before Create's belt slicer gets the click.
 */
@Mixin(BeltBlock.class)
public abstract class TripAnvilBeltBlockMixin {

    @Inject(method = "onRemove", at = @At("HEAD"), remap = false)
    private void createevenmorerecipes$dropTripAnvil(BlockState state, Level level, BlockPos pos, BlockState newState,
                                                      boolean isMoving, CallbackInfo ci) {
        if (!isMoving && !state.is(newState.getBlock()))
            TripAnvils.drop(level, pos);
    }

    /** The rest of the chain is removed without its own onRemove seeing a block entity: drop each segment's anvil first. */
    @WrapOperation(method = "onRemove", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/level/Level;removeBlockEntity(Lnet/minecraft/core/BlockPos;)V"), remap = false)
    private void createevenmorerecipes$dropChainTripAnvil(Level level, BlockPos pos, Operation<Void> original) {
        TripAnvils.drop(level, pos);
        original.call(level, pos);
    }

    @WrapOperation(method = "useItemOn", at = @At(value = "INVOKE",
        target = "Lcom/simibubi/create/content/kinetics/belt/BeltSlicer;useWrench(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/phys/BlockHitResult;Lcom/simibubi/create/content/kinetics/belt/BeltSlicer$Feedback;)Lnet/minecraft/world/ItemInteractionResult;"),
        remap = false)
    private ItemInteractionResult createevenmorerecipes$wrenchTripAnvil(BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hit, BeltSlicer.Feedback feedback,
            Operation<ItemInteractionResult> original) {
        BeltBlockEntity belt = BeltHelper.getSegmentBE(level, pos);
        if (TripAnvils.hasAnvil(belt)) {
            if (!level.isClientSide)
                TripAnvils.takeOut(belt, player);
            return ItemInteractionResult.SUCCESS;
        }
        return original.call(state, level, pos, player, hand, hit, feedback);
    }
}
