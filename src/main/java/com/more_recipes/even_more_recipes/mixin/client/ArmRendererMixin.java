package com.more_recipes.even_more_recipes.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.advanced_logistics.arm.AdvancedArmBlock;
import com.more_recipes.even_more_recipes.advanced_logistics.client.AdvancedArmPartials;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmRenderer;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.world.level.block.state.BlockState;

/** Arm rendering without Flywheel: recoloured parts on the Advanced Mechanical Arm (the cog keeps Create's). */
@Mixin(ArmRenderer.class)
public abstract class ArmRendererMixin {

    @WrapOperation(method = "renderArm", at = @At(value = "INVOKE",
        target = "Lnet/createmod/catnip/render/CachedBuffers;partial(Ldev/engine_room/flywheel/lib/model/baked/PartialModel;Lnet/minecraft/world/level/block/state/BlockState;)Lnet/createmod/catnip/render/SuperByteBuffer;"),
        remap = false)
    private SuperByteBuffer createevenmorerecipes$advancedParts(PartialModel partial, BlockState state,
                                                                Operation<SuperByteBuffer> original) {
        if (state.getBlock() instanceof AdvancedArmBlock)
            partial = AdvancedArmPartials.swap(partial);
        return original.call(partial, state);
    }
}
