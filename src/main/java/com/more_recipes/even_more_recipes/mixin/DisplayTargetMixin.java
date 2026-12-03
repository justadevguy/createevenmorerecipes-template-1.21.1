package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.advanced_logistics.links.AdvancedDisplayLink;
import com.simibubi.create.api.behaviour.display.DisplayTarget;
import com.tterrag.registrate.util.entry.BlockEntry;

import net.minecraft.world.level.block.state.BlockState;

/** A display line reserved by an Advanced Display Link stays reserved (Create only honours its own link). */
@Mixin(DisplayTarget.class)
public abstract class DisplayTargetMixin {

    @WrapOperation(method = "isReserved", at = @At(value = "INVOKE",
        target = "Lcom/tterrag/registrate/util/entry/BlockEntry;has(Lnet/minecraft/world/level/block/state/BlockState;)Z"),
        remap = false)
    private boolean createevenmorerecipes$advancedLink(BlockEntry<?> entry, BlockState state, Operation<Boolean> original) {
        return AdvancedDisplayLink.isDisplayLink(entry, state, original.call(entry, state));
    }
}
