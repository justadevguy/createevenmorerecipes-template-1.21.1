package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.more_recipes.even_more_recipes.advanced_logistics.links.AdvancedRedstoneLink;
import com.simibubi.create.content.redstone.link.IRedstoneLinkable;
import com.simibubi.create.content.redstone.link.RedstoneLinkNetworkHandler;

import net.minecraft.world.level.LevelAccessor;

/** Advanced Redstone Links: unlimited range, and per-receiver power around them (see AdvancedRedstoneLink). */
@Mixin(RedstoneLinkNetworkHandler.class)
public abstract class RedstoneLinkNetworkHandlerMixin {

    @ModifyExpressionValue(method = "withinRange", at = @At(value = "INVOKE",
        target = "Lnet/createmod/catnip/config/ConfigBase$ConfigInt;get()Ljava/lang/Object;"), remap = false)
    private static Object createevenmorerecipes$advancedRange(Object range,
                                                              @Local(argsOnly = true, ordinal = 0) IRedstoneLinkable from,
                                                              @Local(argsOnly = true, ordinal = 1) IRedstoneLinkable to) {
        return AdvancedRedstoneLink.range(range, from, to);
    }

    /** Only the call on the other receivers (an interface call); the actor's own update is a LinkBehaviour call. */
    @WrapOperation(method = "updateNetworkOf", at = @At(value = "INVOKE",
        target = "Lcom/simibubi/create/content/redstone/link/IRedstoneLinkable;setReceivedStrength(I)V"), remap = false)
    private void createevenmorerecipes$powerPerReceiver(IRedstoneLinkable receiver, int power, Operation<Void> original,
                                                        @Local(argsOnly = true) LevelAccessor level,
                                                        @Local(argsOnly = true) IRedstoneLinkable actor) {
        if (AdvancedRedstoneLink.unlimited(actor, receiver))
            power = AdvancedRedstoneLink.powerFor(level, receiver);
        original.call(receiver, power);
    }
}
