package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.logext.vault.LogExtVaultInv;
import com.more_recipes.even_more_recipes.logext.vault.VaultExt;
import com.more_recipes.even_more_recipes.logext.vault.VaultExtHolder;
import com.more_recipes.even_more_recipes.logext.vault.VaultInvIO;
import com.simibubi.create.api.connectivity.ConnectivityHandler;
import com.simibubi.create.content.logistics.vault.ItemVaultBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.inventory.VersionedInventoryWrapper;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * A vault multiblock looks up its parts by its own block entity type, so metal vaults gather their own blocks. Also the hook
 * of the Logistics Extensions: the controller keeps the extensions on it ({@link VaultExtHolder}), the capability it builds
 * is wrapped in {@link LogExtVaultInv} (filter, stack size, lock), and inventories with stacks past 99 are saved with
 * {@link VaultInvIO}.
 */
@Mixin(ItemVaultBlockEntity.class)
public abstract class ItemVaultBlockEntityMixin implements VaultExtHolder {

    @Unique
    private VaultExt createevenmorerecipes$ext;

    @Override
    public VaultExt logext$vaultExt() {
        if (createevenmorerecipes$ext == null)
            createevenmorerecipes$ext = new VaultExt((ItemVaultBlockEntity) (Object) this);
        return createevenmorerecipes$ext;
    }

    @WrapOperation(method = "initCapability", at = @At(value = "INVOKE",
        target = "Lcom/simibubi/create/api/connectivity/ConnectivityHandler;partAt(Lnet/minecraft/world/level/block/entity/BlockEntityType;Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/entity/BlockEntity;"),
        remap = false)
    private BlockEntity createevenmorerecipes$ownType(BlockEntityType<?> type, BlockGetter level, BlockPos pos,
                                                      Operation<BlockEntity> original) {
        return original.call(((BlockEntity) (Object) this).getType(), level, pos);
    }

    /** The multiblock's combined inventory goes through the extension wrapper (inside Create's version wrapper). */
    @WrapOperation(method = "initCapability", at = @At(value = "NEW",
        target = "(Lnet/neoforged/neoforge/items/IItemHandlerModifiable;)Lcom/simibubi/create/foundation/blockEntity/behaviour/inventory/VersionedInventoryWrapper;"),
        remap = false)
    private VersionedInventoryWrapper createevenmorerecipes$extended(IItemHandlerModifiable combined,
                                                                     Operation<VersionedInventoryWrapper> original) {
        return original.call(new LogExtVaultInv((ItemVaultBlockEntity) (Object) this, combined));
    }

    @WrapOperation(method = "write", at = @At(value = "INVOKE",
        target = "Lnet/neoforged/neoforge/items/ItemStackHandler;serializeNBT(Lnet/minecraft/core/HolderLookup$Provider;)Lnet/minecraft/nbt/CompoundTag;"),
        remap = false)
    private CompoundTag createevenmorerecipes$saveBig(ItemStackHandler handler, HolderLookup.Provider registries,
                                                      Operation<CompoundTag> original) {
        return VaultInvIO.hasOverfull(handler) ? VaultInvIO.save(handler, registries) : original.call(handler, registries);
    }

    @WrapOperation(method = "read", at = @At(value = "INVOKE",
        target = "Lnet/neoforged/neoforge/items/ItemStackHandler;deserializeNBT(Lnet/minecraft/core/HolderLookup$Provider;Lnet/minecraft/nbt/CompoundTag;)V"),
        remap = false)
    private void createevenmorerecipes$loadBig(ItemStackHandler handler, HolderLookup.Provider registries, CompoundTag tag,
                                               Operation<Void> original) {
        original.call(handler, registries, tag);
        VaultInvIO.fixCounts(handler, tag);
    }
}
