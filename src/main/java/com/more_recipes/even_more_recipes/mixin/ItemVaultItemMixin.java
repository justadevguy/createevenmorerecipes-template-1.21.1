package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.api.connectivity.ConnectivityHandler;
import com.simibubi.create.content.logistics.vault.ItemVaultItem;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

/** Placing along a metal vault's face fills the layer with the same metal vault. */
@Mixin(ItemVaultItem.class)
public abstract class ItemVaultItemMixin {

    @WrapOperation(method = "tryMultiPlace", at = @At(value = "INVOKE",
        target = "Lcom/simibubi/create/api/connectivity/ConnectivityHandler;partAt(Lnet/minecraft/world/level/block/entity/BlockEntityType;Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/entity/BlockEntity;"),
        remap = false)
    private BlockEntity createevenmorerecipes$ownType(BlockEntityType<?> type, BlockGetter level, BlockPos pos,
                                                      Operation<BlockEntity> original) {
        if (((BlockItem) (Object) this).getBlock() instanceof IBE<?> ibe)
            return original.call(ibe.getBlockEntityType(), level, pos);
        return original.call(type, level, pos);
    }
}
