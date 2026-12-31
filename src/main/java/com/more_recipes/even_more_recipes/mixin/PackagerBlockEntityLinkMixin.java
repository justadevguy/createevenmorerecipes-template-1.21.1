package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.logistics2.link.LinkRanking;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.logistics.packager.PackagerBlockEntity;
import com.tterrag.registrate.util.entry.BlockEntry;

import net.minecraft.world.level.block.state.BlockState;

/** A packager counts a Priority Link or Reserve Link next to it as its Stock Link (linked state, flash, promises). */
@Mixin(PackagerBlockEntity.class)
public abstract class PackagerBlockEntityLinkMixin {

    @WrapOperation(method = { "getLinkPos", "flashLink", "submitNewArrivals" }, at = @At(value = "INVOKE",
        target = "Lcom/tterrag/registrate/util/entry/BlockEntry;has(Lnet/minecraft/world/level/block/state/BlockState;)Z"),
        remap = false)
    private boolean createevenmorerecipes$rankedLinks(BlockEntry<?> entry, BlockState state, Operation<Boolean> original) {
        return original.call(entry, state) || entry == AllBlocks.STOCK_LINK && LinkRanking.isRankedLink(state);
    }
}
