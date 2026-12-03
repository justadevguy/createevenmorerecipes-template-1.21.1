package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.advanced_logistics.links.AdvancedRedstoneLink;
import com.simibubi.create.content.redstone.link.RedstoneLinkBlockEntity;
import com.tterrag.registrate.util.entry.BlockEntry;

import net.minecraft.world.level.block.state.BlockState;

/** A receiving link only updates its POWERED state (and its neighbours) on Create's block: accept ours too. */
@Mixin(RedstoneLinkBlockEntity.class)
public abstract class RedstoneLinkBlockEntityMixin {

    @WrapOperation(method = "tick", at = @At(value = "INVOKE",
        target = "Lcom/tterrag/registrate/util/entry/BlockEntry;has(Lnet/minecraft/world/level/block/state/BlockState;)Z"),
        remap = false)
    private boolean createevenmorerecipes$advancedLink(BlockEntry<?> entry, BlockState state, Operation<Boolean> original) {
        return AdvancedRedstoneLink.isRedstoneLink(entry, state, original.call(entry, state));
    }
}
