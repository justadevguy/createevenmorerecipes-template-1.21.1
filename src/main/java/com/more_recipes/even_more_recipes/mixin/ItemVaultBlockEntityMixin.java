package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.api.connectivity.ConnectivityHandler;
import com.simibubi.create.content.logistics.vault.ItemVaultBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

/** A vault multiblock looks up its parts by its own block entity type, so metal vaults gather their own blocks. */
@Mixin(ItemVaultBlockEntity.class)
public abstract class ItemVaultBlockEntityMixin {

    @WrapOperation(method = "initCapability", at = @At(value = "INVOKE",
        target = "Lcom/simibubi/create/api/connectivity/ConnectivityHandler;partAt(Lnet/minecraft/world/level/block/entity/BlockEntityType;Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/entity/BlockEntity;"),
        remap = false)
    private BlockEntity createevenmorerecipes$ownType(BlockEntityType<?> type, BlockGetter level, BlockPos pos,
                                                      Operation<BlockEntity> original) {
        return original.call(((BlockEntity) (Object) this).getType(), level, pos);
    }
}
