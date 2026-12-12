package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.simibubi.create.content.logistics.vault.ItemVaultBlock;

import net.minecraft.world.level.block.state.BlockState;

/** Every metal vault counts as a vault (axis, large flag, placement, wrench splitting). */
@Mixin(ItemVaultBlock.class)
public abstract class ItemVaultBlockMixin {

    @ModifyReturnValue(method = "isVault", at = @At("RETURN"), remap = false)
    private static boolean createevenmorerecipes$allVaults(boolean original, BlockState state) {
        return original || state.getBlock() instanceof ItemVaultBlock;
    }
}
