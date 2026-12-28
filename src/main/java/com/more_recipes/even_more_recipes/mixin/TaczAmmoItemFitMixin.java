package com.more_recipes.even_more_recipes.mixin;

import com.more_recipes.even_more_recipes.tacz.specialammo.SpecialAmmo;
import com.tacz.guns.api.item.nbt.AmmoItemDataAccessor;
import com.tacz.guns.item.AmmoItem;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;

/** Loose rounds: any kind of the gun's caliber, not only the one its data names. */
@Mixin(value = AmmoItem.class, remap = false)
public abstract class TaczAmmoItemFitMixin implements AmmoItemDataAccessor {

    @Override
    public boolean isAmmoOfGun(ItemStack gun, ItemStack ammo) {
        return SpecialAmmo.fits(gun, getAmmoId(ammo));
    }
}
