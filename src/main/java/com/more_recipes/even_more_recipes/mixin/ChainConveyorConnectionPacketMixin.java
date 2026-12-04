package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.more_recipes.even_more_recipes.network.chain.ReinforcedChains;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorBlockEntity;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorConnectionPacket;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.phys.Vec3;

/**
 * Server side of connecting two chain conveyors: Reinforced Chain may span twice Create's length, marks the new link
 * reinforced, and a reinforced link taken apart gives back Reinforced Chain.
 */
@Mixin(ChainConveyorConnectionPacket.class)
public abstract class ChainConveyorConnectionPacketMixin {

    @Shadow(remap = false) @Final private BlockPos targetPos;
    @Shadow(remap = false) @Final private ItemStack chain;
    @Shadow(remap = false) @Final private boolean connect;

    /** Create checks distance against {@code maxRange() - 16}; allow the reinforced length, then check plain chain below. */
    @ModifyReturnValue(method = "maxRange", at = @At("RETURN"), remap = false)
    private int createevenmorerecipes$reinforcedRange(int range) {
        return ReinforcedChains.maxLength(range - 16, true) + 16;
    }

    @Inject(method = "applySettings(Lnet/minecraft/server/level/ServerPlayer;Lcom/simibubi/create/content/kinetics/chainConveyor/ChainConveyorBlockEntity;)V",
        at = @At("HEAD"), cancellable = true, remap = false)
    private void createevenmorerecipes$plainLength(ServerPlayer player, ChainConveyorBlockEntity be, CallbackInfo ci) {
        // Global distance (block corners, as closerThan measures), so a link to or on a Sable sub-level is
        // measured where it actually is.
        double max = ReinforcedChains.createMaxLength() + 1;
        if (connect && !ReinforcedChains.isReinforcedChain(chain)
            && SableCompat.distanceSqr(be.getLevel(), Vec3.atLowerCornerOf(be.getBlockPos()), Vec3.atLowerCornerOf(targetPos)) >= max * max)
            ci.cancel();
    }

    /** Taking a link apart gives back the chain it was made of. */
    @ModifyArg(method = "applySettings(Lnet/minecraft/server/level/ServerPlayer;Lcom/simibubi/create/content/kinetics/chainConveyor/ChainConveyorBlockEntity;)V",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;<init>(Lnet/minecraft/world/level/ItemLike;I)V"),
        remap = false)
    private ItemLike createevenmorerecipes$refund(ItemLike item, @Local(argsOnly = true) ChainConveyorBlockEntity be) {
        return ReinforcedChains.refund(item, ReinforcedChains.isReinforced(be, targetPos.subtract(be.getBlockPos())));
    }

    @Inject(method = "applySettings(Lnet/minecraft/server/level/ServerPlayer;Lcom/simibubi/create/content/kinetics/chainConveyor/ChainConveyorBlockEntity;)V",
        at = @At("TAIL"), remap = false)
    private void createevenmorerecipes$markReinforced(ServerPlayer player, ChainConveyorBlockEntity be, CallbackInfo ci) {
        BlockPos connection = targetPos.subtract(be.getBlockPos());
        if (connect && ReinforcedChains.isReinforcedChain(chain) && be.connections.contains(connection))
            ReinforcedChains.setReinforced(be, connection);
    }
}
