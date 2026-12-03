package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.advanced_logistics.links.AdvancedRedstoneLink;
import com.simibubi.create.content.redstone.link.controller.LinkedControllerItem;
import com.tterrag.registrate.util.entry.BlockEntry;

import net.minecraft.world.level.block.state.BlockState;

/** Clicking an Advanced Redstone Link with a Linked Controller enters bind mode, as on Create's link. */
@Mixin(LinkedControllerItem.class)
public abstract class LinkedControllerItemMixin {

    // The method also tests for the Lectern Controller; isRedstoneLink compares the entry.
    @WrapOperation(method = "onItemUseFirst", at = @At(value = "INVOKE",
        target = "Lcom/tterrag/registrate/util/entry/BlockEntry;has(Lnet/minecraft/world/level/block/state/BlockState;)Z"),
        remap = false)
    private boolean createevenmorerecipes$advancedLink(BlockEntry<?> entry, BlockState state, Operation<Boolean> original) {
        return AdvancedRedstoneLink.isRedstoneLink(entry, state, original.call(entry, state));
    }
}
