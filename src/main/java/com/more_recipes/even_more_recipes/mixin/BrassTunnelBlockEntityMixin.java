package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.transport.tunnel.TierTunnelBlock;
import com.more_recipes.even_more_recipes.transport.tunnel.TierTunnelBlockEntity;
import com.simibubi.create.content.logistics.tunnel.BrassTunnelBlockEntity;
import com.tterrag.registrate.util.entry.BlockEntry;

import net.minecraft.world.level.block.state.BlockState;

/** Lets Create's Brass Tunnel code run the metal tunnels (connecting, splitting, filters) and applies the tier timer. */
@Mixin(BrassTunnelBlockEntity.class)
public abstract class BrassTunnelBlockEntityMixin {

    @WrapOperation(method = {"hasDistributionBehaviour", "addValidOutputsOf", "getAdjacent"},
        at = @At(value = "INVOKE",
            target = "Lcom/tterrag/registrate/util/entry/BlockEntry;has(Lnet/minecraft/world/level/block/state/BlockState;)Z"),
        remap = false)
    private boolean createevenmorerecipes$acceptTierTunnel(BlockEntry<?> entry, BlockState state, Operation<Boolean> original) {
        return original.call(entry, state) || state.getBlock() instanceof TierTunnelBlock;
    }

    @ModifyExpressionValue(method = "tick", at = @At(value = "INVOKE",
        target = "Lnet/createmod/catnip/config/ConfigBase$ConfigInt;get()Ljava/lang/Object;"), remap = false)
    private Object createevenmorerecipes$tierTimer(Object original) {
        return (Object) this instanceof TierTunnelBlockEntity tier ? (Object) tier.tier.tunnelTimer : original;
    }
}
