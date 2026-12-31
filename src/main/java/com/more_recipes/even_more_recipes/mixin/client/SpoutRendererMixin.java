package com.more_recipes.even_more_recipes.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.compressed_spout.CompressedSpoutBlock;
import com.more_recipes.even_more_recipes.compressed_spout.client.CompressedSpoutPartials;
import com.more_recipes.even_more_recipes.supercompressed.SupercompressedSpoutBlock;
import com.simibubi.create.content.fluids.spout.SpoutRenderer;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.world.level.block.state.BlockState;

/** Compressed-copper (titanium on the Supercompressed one) nozzle parts on the Compressed Spout (Create's renderer draws its own parts). */
@Mixin(SpoutRenderer.class)
public abstract class SpoutRendererMixin {

    @WrapOperation(method = "renderSafe(Lcom/simibubi/create/content/fluids/spout/SpoutBlockEntity;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V",
        at = @At(value = "INVOKE",
            target = "Lnet/createmod/catnip/render/CachedBuffers;partial(Ldev/engine_room/flywheel/lib/model/baked/PartialModel;Lnet/minecraft/world/level/block/state/BlockState;)Lnet/createmod/catnip/render/SuperByteBuffer;"),
        remap = false)
    private SuperByteBuffer createevenmorerecipes$compressedNozzle(PartialModel partial, BlockState state,
                                                                  Operation<SuperByteBuffer> original) {
        if (state.getBlock() instanceof SupercompressedSpoutBlock)
            partial = CompressedSpoutPartials.swapSuper(partial);
        else if (state.getBlock() instanceof CompressedSpoutBlock)
            partial = CompressedSpoutPartials.swap(partial);
        return original.call(partial, state);
    }
}
