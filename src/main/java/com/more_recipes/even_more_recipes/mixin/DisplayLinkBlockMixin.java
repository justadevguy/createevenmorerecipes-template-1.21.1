package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.advanced_logistics.links.AdvancedDisplayLink;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkBlock;
import com.tterrag.registrate.util.entry.BlockEntry;

import net.minecraft.world.level.block.state.BlockState;

/** Sources (Nixie Tubes, stations, ...) push updates to the Display Links next to them: include ours. */
@Mixin(DisplayLinkBlock.class)
public abstract class DisplayLinkBlockMixin {

    @WrapOperation(method = "forEachAttachedGatherer", at = @At(value = "INVOKE",
        target = "Lcom/tterrag/registrate/util/entry/BlockEntry;has(Lnet/minecraft/world/level/block/state/BlockState;)Z"),
        remap = false)
    private static boolean createevenmorerecipes$advancedLink(BlockEntry<?> entry, BlockState state, Operation<Boolean> original) {
        return AdvancedDisplayLink.isDisplayLink(entry, state, original.call(entry, state));
    }
}
