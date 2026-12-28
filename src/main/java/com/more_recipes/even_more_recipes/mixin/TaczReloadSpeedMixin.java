package com.more_recipes.even_more_recipes.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.more_recipes.even_more_recipes.tacz.ammobox.AmmoBoxes;
import com.tacz.guns.item.ModernKineticGunScriptAPI;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** A fast-reload Ammo Box makes TaCZ's reload clock run a quarter faster (reloads take 80% of the time). */
@Mixin(value = ModernKineticGunScriptAPI.class, remap = false)
public abstract class TaczReloadSpeedMixin {

    @Shadow
    private LivingEntity shooter;
    @Shadow
    private ItemStack itemStack;

    @ModifyReturnValue(method = "getReloadTime", at = @At("RETURN"))
    private long createevenmorerecipes$fasterReload(long time) {
        return time > 0 && AmmoBoxes.reloadsFast(shooter, itemStack) ? time * 5 / 4 : time;
    }
}
