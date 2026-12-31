package com.more_recipes.even_more_recipes.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.compressed_frogport.CompressedFrogportBlock;
import com.more_recipes.even_more_recipes.compressed_frogport.client.CompressedFrogportPartials;
import com.more_recipes.even_more_recipes.logistics2.locker.ParcelLockerBlock;
import com.more_recipes.even_more_recipes.logistics2.locker.client.ParcelLockerPartials;
import com.more_recipes.even_more_recipes.network.client.CargoFrogportPartials;
import com.more_recipes.even_more_recipes.network.frogport.CargoFrogportBlock;
import com.more_recipes.even_more_recipes.postal.client.PostalFrogPartials;
import com.more_recipes.even_more_recipes.postal.frog.PostalFrogportBlock;
import com.simibubi.create.content.logistics.packagePort.frogport.FrogportRenderer;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.world.level.block.state.BlockState;

/** Recoloured frog parts on the Compressed Frogport when Flywheel is off. */
@Mixin(FrogportRenderer.class)
public abstract class FrogportRendererMixin {

    @WrapOperation(method = "renderSafe(Lcom/simibubi/create/content/logistics/packagePort/frogport/FrogportBlockEntity;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V",
        at = @At(value = "INVOKE",
            target = "Lnet/createmod/catnip/render/CachedBuffers;partial(Ldev/engine_room/flywheel/lib/model/baked/PartialModel;Lnet/minecraft/world/level/block/state/BlockState;)Lnet/createmod/catnip/render/SuperByteBuffer;"),
        remap = false)
    private SuperByteBuffer createevenmorerecipes$compressedParts(PartialModel partial, BlockState state,
                                                                 Operation<SuperByteBuffer> original) {
        if (state.getBlock() instanceof PostalFrogportBlock postal)
            partial = PostalFrogPartials.swap(postal.skin(), partial);
        else if (state.getBlock() instanceof ParcelLockerBlock)
            partial = ParcelLockerPartials.swap(partial);
        else if (state.getBlock() instanceof CargoFrogportBlock)
            partial = CargoFrogportPartials.swap(partial);
        else if (state.getBlock() instanceof CompressedFrogportBlock)
            partial = CompressedFrogportPartials.swap(partial);
        return original.call(partial, state);
    }
}
