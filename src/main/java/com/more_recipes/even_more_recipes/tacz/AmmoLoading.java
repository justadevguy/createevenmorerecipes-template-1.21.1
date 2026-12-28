package com.more_recipes.even_more_recipes.tacz;

import com.more_recipes.even_more_recipes.tacz.specialammo.SpecialAmmo;
import java.util.Optional;

import com.simibubi.create.content.kinetics.deployer.DeployerRecipeSearchEvent;
import com.tacz.guns.api.DefaultAssets;
import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.item.IAmmo;
import com.tacz.guns.api.item.IAmmoBox;
import com.more_recipes.even_more_recipes.tacz.ammobox.AmmoBoxItem;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.config.sync.SyncConfig;
import com.tacz.guns.util.AttachmentDataUtils;

import net.minecraft.world.item.ItemStack;

/**
 * Putting TaCZ ammo into guns and Ammo Boxes without a player: used by Deployers (on belts and Depots) and by
 * Deployers that fire guns (refilling the magazine from the ammo they keep).
 */
public final class AmmoLoading {

    /**
     * Moves rounds from {@code ammo} into the gun's magazine (up to its size, with attachments) or into the Ammo
     * Box (empty or holding the same ammo, up to its level's capacity). Shrinks {@code ammo} unless simulating.
     * Returns the number of rounds moved.
     */
    public static int load(ItemStack target, ItemStack ammo, boolean simulate) {
        if (target.isEmpty() || ammo.isEmpty() || IAmmo.getIAmmoOrNull(ammo) == null)
            return 0;
        IGun gun = IGun.getIGunOrNull(target);
        if (gun != null)
            return loadGun(gun, target, ammo, simulate);
        if (target.getItem() instanceof IAmmoBox box)
            return fillBox(box, target, ammo, simulate);
        return 0;
    }

    private static int loadGun(IGun gun, ItemStack gunStack, ItemStack ammo, boolean simulate) {
        if (gun.useDummyAmmo(gunStack) || !IAmmo.getIAmmoOrNull(ammo).isAmmoOfGun(gunStack, ammo))
            return 0;
        int capacity = magazineSize(gun, gunStack);
        int moved = Math.min(ammo.getCount(), capacity - gun.getCurrentAmmoCount(gunStack));
        if (moved <= 0)
            return 0;
        if (!simulate) {
            SpecialAmmo.setLoaded(gunStack, IAmmo.getIAmmoOrNull(ammo).getAmmoId(ammo));
            gun.setCurrentAmmoCount(gunStack, gun.getCurrentAmmoCount(gunStack) + moved);
            ammo.shrink(moved);
        }
        return moved;
    }

    /** Magazine size of the gun, including attachments (extended mags). */
    public static int magazineSize(IGun gun, ItemStack gunStack) {
        return TimelessAPI.getCommonGunIndex(gun.getGunId(gunStack))
            .map(index -> AttachmentDataUtils.getAmmoCountWithAttachment(gunStack, index.getGunData()))
            .orElse(0);
    }

    private static int fillBox(IAmmoBox box, ItemStack boxStack, ItemStack ammo, boolean simulate) {
        if (box.isCreative(boxStack) || box.isAllTypeCreative(boxStack))
            return 0;
        var ammoId = IAmmo.getIAmmoOrNull(ammo).getAmmoId(ammo);
        if (box instanceof AmmoBoxItem tiered) { // several calibers, its own capacity
            int moved = tiered.insert(boxStack, ammoId, ammo.getCount(), simulate);
            if (!simulate)
                ammo.shrink(moved);
            return moved;
        }
        var boxAmmo = box.getAmmoId(boxStack);
        boolean empty = boxAmmo.equals(DefaultAssets.EMPTY_AMMO_ID) || box.getAmmoCount(boxStack) <= 0;
        if (!empty && !boxAmmo.equals(ammoId))
            return 0;
        // TaCZ's own formula: ammo stack size x configured box stacks x (level + 1).
        int capacity = TimelessAPI.getCommonAmmoIndex(ammoId)
            .map(index -> index.getStackSize() * SyncConfig.AMMO_BOX_STACK_SIZE.get() * (box.getAmmoLevel(boxStack) + 1))
            .orElse(0);
        int current = empty ? 0 : box.getAmmoCount(boxStack);
        int moved = Math.min(ammo.getCount(), capacity - current);
        if (moved <= 0)
            return 0;
        if (!simulate) {
            if (empty)
                box.setAmmoId(boxStack, ammoId);
            box.setAmmoCount(boxStack, current + moved);
            ammo.shrink(moved);
        }
        return moved;
    }

    /**
     * Deployer recipe lookup (Create posts this for every item a belt or Depot brings under a Deployer): a Deployer
     * holding ammo over a gun or Ammo Box that can take it gets the ammo-loading "recipe", which
     * BeltDeployerCallbacksMixin carries out. Priority 150 puts it above sequenced assembly (100).
     */
    public static void onDeployerRecipeSearch(DeployerRecipeSearchEvent event) {
        if (!event.shouldAddRecipeWithPriority(AmmoLoadingRecipe.PRIORITY))
            return;
        ItemStack target = event.getInventory().getItem(0);
        ItemStack held = event.getInventory().getItem(1);
        if (load(target.copyWithCount(1), held.copy(), true) > 0)
            event.addRecipe(() -> Optional.of(AmmoLoadingRecipe.HOLDER), AmmoLoadingRecipe.PRIORITY);
    }

    private AmmoLoading() {}
}
