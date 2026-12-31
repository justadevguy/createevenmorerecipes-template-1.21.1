package com.more_recipes.even_more_recipes.mixin;

import com.more_recipes.even_more_recipes.tacz.specialammo.SpecialAmmo;
import com.tacz.guns.api.item.nbt.AmmoBoxItemDataAccessor;
import com.tacz.guns.item.AmmoBoxItem;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;

/** TaCZ's own Ammo Boxes: the same rule as loose rounds. Creative all-type boxes keep TaCZ's answer. */
@Mixin(value = AmmoBoxItem.class, remap = false)
public abstract class TaczAmmoBoxFitMixin implements AmmoBoxItemDataAccessor {

    @Override
    public boolean isAmmoBoxOfGun(ItemStack gun, ItemStack box) {
        if (isAllTypeCreative(box))
            return AmmoBoxItemDataAccessor.super.isAmmoBoxOfGun(gun, box);
        return SpecialAmmo.fits(gun, getAmmoId(box));
    }
}
