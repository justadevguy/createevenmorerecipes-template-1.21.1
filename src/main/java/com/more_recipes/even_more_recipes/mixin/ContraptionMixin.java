package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.contraptions.Contraption;
import com.tterrag.registrate.util.entry.BlockEntry;

import net.minecraft.world.level.block.state.BlockState;

/**
 * When a contraption carries a windmill bearing, Create stops the windmill and takes its sails along, but only for its
 * own bearing block. Treat the Compressed Windmill Bearing the same.
 */
@Mixin(Contraption.class)
public abstract class ContraptionMixin {

    @WrapOperation(method = "moveBlock",
        at = @At(value = "INVOKE",
            target = "Lcom/tterrag/registrate/util/entry/BlockEntry;has(Lnet/minecraft/world/level/block/state/BlockState;)Z"),
        remap = false)
    private boolean createevenmorerecipes$compressedWindmill(BlockEntry<?> entry, BlockState state,
                                                             Operation<Boolean> original) {
        if (entry == AllBlocks.WINDMILL_BEARING && state.is(CreateEvenMoreRecipes.COMPRESSED_WINDMILL_BEARING.get()))
            return true;
        return original.call(entry, state);
    }
}
