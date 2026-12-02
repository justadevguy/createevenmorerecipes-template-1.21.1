package com.more_recipes.even_more_recipes.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.more_recipes.even_more_recipes.extreme_burner.ExtremeBlazeBurnerBlock;
import com.more_recipes.even_more_recipes.extreme_burner.client.UltraBurnerPartials;
import com.simibubi.create.content.processing.burner.BlazeBurnerRenderer;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.createmod.catnip.render.SpriteShiftEntry;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.world.level.block.state.BlockState;

/** Fallback rendering (Flywheel off): purple blaze, rods and flame on an Ultra-heated Extreme Blaze Burner. */
@Mixin(BlazeBurnerRenderer.class)
public abstract class BlazeBurnerRendererMixin {

    @WrapOperation(method = "renderShared",
        at = @At(value = "INVOKE",
            target = "Lnet/createmod/catnip/render/CachedBuffers;partial(Ldev/engine_room/flywheel/lib/model/baked/PartialModel;Lnet/minecraft/world/level/block/state/BlockState;)Lnet/createmod/catnip/render/SuperByteBuffer;"),
        remap = false)
    private static SuperByteBuffer createevenmorerecipes$ultraParts(PartialModel partial, BlockState state,
                                                                    Operation<SuperByteBuffer> original) {
        if (ExtremeBlazeBurnerBlock.isUltra(state))
            partial = UltraBurnerPartials.swap(partial);
        return original.call(partial, state);
    }

    @ModifyExpressionValue(method = "renderShared",
        at = @At(value = "FIELD",
            target = "Lcom/simibubi/create/AllSpriteShifts;SUPER_BURNER_FLAME:Lnet/createmod/catnip/render/SpriteShiftEntry;"),
        remap = false)
    private static SpriteShiftEntry createevenmorerecipes$ultraFlame(SpriteShiftEntry flame,
                                                                     @Local(argsOnly = true) BlockState blockState) {
        return ExtremeBlazeBurnerBlock.isUltra(blockState) ? UltraBurnerPartials.FLAME : flame;
    }
}
