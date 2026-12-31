package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.more_recipes.even_more_recipes.supply.tracking.Tracking;
import com.simibubi.create.content.logistics.box.PackageItem;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Tracking: a player opened a package. Not a right-click event: a plain right-click throws the package, and opening it while
 * looking at a block goes through {@code useOn}. Both ways of opening call {@code open}.
 */
@Mixin(PackageItem.class)
public abstract class PackageItemTrackingMixin {

    @Inject(method = "open", at = @At("HEAD"), remap = false)
    private void createevenmorerecipes$opened(Level level, Player player, InteractionHand hand,
                                              CallbackInfoReturnable<InteractionResultHolder<ItemStack>> cir) {
        if (!level.isClientSide())
            Tracking.opened(player, player.getItemInHand(hand));
    }
}
