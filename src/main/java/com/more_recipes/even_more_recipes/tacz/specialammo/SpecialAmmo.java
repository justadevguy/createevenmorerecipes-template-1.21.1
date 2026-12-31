package com.more_recipes.even_more_recipes.tacz.specialammo;

import org.jetbrains.annotations.Nullable;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.IntSupplier;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.tacz.ammobox.AmmoBoxItem;
import com.tacz.guns.api.DefaultAssets;
import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.item.IAmmo;
import com.tacz.guns.api.item.IAmmoBox;
import com.tacz.guns.api.item.IGun;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * Which rounds a gun takes, and which one it holds. A gun takes every round of the caliber its data names; while it has
 * rounds in it only that kind, so kinds never mix. The kind loaded and the kind picked with the switch key are saved on the gun.
 */
public final class SpecialAmmo {

    private static final String LOADED = "CemrAmmo";
    private static final String SELECTED = "CemrAmmoPick";
    /** While a reload takes rounds from the inventory: the one kind it may take. */
    private static final ThreadLocal<ResourceLocation> LOCK = new ThreadLocal<>();

    /** The round type of one of our rounds ("cryo_308"), or null for any other ammo. */
    public static @Nullable String type(ResourceLocation ammo) {
        if (!ammo.getNamespace().equals(CreateEvenMoreRecipes.MODID))
            return null;
        String path = ammo.getPath();
        for (String type : GeneratedRounds.ROUNDS.keySet())
            if (path.startsWith(type + "_") && GeneratedRounds.CALIBERS.contains(path.substring(type.length() + 1)))
                return type;
        return null;
    }

    public static GeneratedRounds.@Nullable Round round(ResourceLocation ammo) {
        String type = type(ammo);
        return type == null ? null : GeneratedRounds.ROUNDS.get(type);
    }

    private static boolean special(ResourceLocation ammo) {
        return type(ammo) != null
            || ammo.getNamespace().equals(CreateEvenMoreRecipes.MODID) && GeneratedRounds.LEGACY.containsKey(ammo.getPath());
    }

    /** The standard round this one is a variant of; itself if it is not a variant. */
    public static ResourceLocation caliber(ResourceLocation ammo) {
        String type = type(ammo);
        if (type != null) {
            String own = ammo.getPath().substring(type.length() + 1);
            return ResourceLocation.fromNamespaceAndPath(
                GeneratedRounds.OWN.contains(own) ? CreateEvenMoreRecipes.MODID : "tacz", own);
        }
        if (ammo.getNamespace().equals(CreateEvenMoreRecipes.MODID)) {
            String caliber = GeneratedRounds.LEGACY.get(ammo.getPath());
            if (caliber != null)
                return ResourceLocation.fromNamespaceAndPath("tacz", caliber);
        }
        return ammo;
    }

    /** The ammo the gun's own data names. */
    public static @Nullable ResourceLocation gunAmmo(ItemStack gun) {
        IGun iGun = IGun.getIGunOrNull(gun);
        if (iGun == null)
            return null;
        return TimelessAPI.getCommonGunIndex(iGun.getGunId(gun)).map(index -> index.getGunData().getAmmoId()).orElse(null);
    }

    /** True if the gun could ever take this ammo. A gun made for a special round takes no plain ones. */
    public static boolean sameCaliber(ItemStack gun, ResourceLocation ammo) {
        ResourceLocation own = gunAmmo(gun);
        if (own == null || !caliber(own).equals(caliber(ammo)))
            return false;
        return !special(own) || special(ammo);
    }

    /** True if the gun takes this ammo now. */
    public static boolean fits(ItemStack gun, ResourceLocation ammo) {
        if (!sameCaliber(gun, ammo))
            return false;
        ResourceLocation lock = LOCK.get();
        if (lock != null)
            return ammo.equals(lock);
        return !hasRounds(gun) || ammo.equals(loaded(gun));
    }

    private static boolean hasRounds(ItemStack gun) {
        IGun iGun = IGun.getIGunOrNull(gun);
        return iGun != null && (iGun.getCurrentAmmoCount(gun) > 0 || iGun.hasBulletInBarrel(gun));
    }

    private static @Nullable ResourceLocation read(ItemStack gun, String key) {
        String value = gun.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getString(key);
        return value.isEmpty() ? null : ResourceLocation.tryParse(value);
    }

    private static void write(ItemStack gun, String key, @Nullable ResourceLocation value) {
        CustomData.update(DataComponents.CUSTOM_DATA, gun, tag -> {
            if (value == null)
                tag.remove(key);
            else
                tag.putString(key, value.toString());
        });
    }

    /** The round in the gun: the one saved on it, else the gun's own. */
    public static ResourceLocation loaded(ItemStack gun) {
        ResourceLocation saved = read(gun, LOADED);
        ResourceLocation own = gunAmmo(gun);
        if (saved != null && sameCaliber(gun, saved))
            return saved;
        return own == null ? DefaultAssets.EMPTY_AMMO_ID : own;
    }

    public static void setLoaded(ItemStack gun, ResourceLocation ammo) {
        ResourceLocation target = ammo.equals(gunAmmo(gun)) ? null : ammo;
        if (!Objects.equals(target, read(gun, LOADED)))
            write(gun, LOADED, target);
    }

    public static @Nullable ResourceLocation selected(ItemStack gun) {
        return read(gun, SELECTED);
    }

    public static void select(ItemStack gun, ResourceLocation ammo) {
        write(gun, SELECTED, ammo);
    }

    /** Every kind of this gun's caliber in the inventory, loose or boxed, in slot order. */
    public static List<ResourceLocation> carried(IItemHandler inventory, ItemStack gun) {
        Set<ResourceLocation> found = new LinkedHashSet<>();
        for (int i = 0; i < inventory.getSlots(); i++) {
            ItemStack stack = inventory.getStackInSlot(i);
            if (stack.getItem() instanceof IAmmo ammo)
                found.add(ammo.getAmmoId(stack));
            else if (stack.getItem() instanceof AmmoBoxItem box)
                found.addAll(box.ammoIds(stack));
            else if (stack.getItem() instanceof IAmmoBox box && box.getAmmoCount(stack) > 0)
                found.add(box.getAmmoId(stack));
        }
        found.removeIf(id -> !sameCaliber(gun, id));
        return new ArrayList<>(found);
    }

    /** Runs TaCZ's "take rounds from the inventory" for one kind only, and saves that kind on the gun. */
    public static int extract(IItemHandler inventory, ItemStack gun, IntSupplier original) {
        ResourceLocation target;
        if (hasRounds(gun)) {
            target = loaded(gun);
        } else {
            List<ResourceLocation> carried = carried(inventory, gun);
            ResourceLocation pick = selected(gun);
            if (pick != null && carried.contains(pick))
                target = pick;
            else if (carried.contains(loaded(gun)))
                target = loaded(gun);
            else
                target = carried.isEmpty() ? null : carried.get(0);
        }
        if (target == null)
            return original.getAsInt();
        LOCK.set(target);
        try {
            int taken = original.getAsInt();
            if (taken > 0)
                setLoaded(gun, target);
            return taken;
        } finally {
            LOCK.remove();
        }
    }

    private SpecialAmmo() {}
}
