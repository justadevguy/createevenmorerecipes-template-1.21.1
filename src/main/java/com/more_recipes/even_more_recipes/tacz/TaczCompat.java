package com.more_recipes.even_more_recipes.tacz;

import java.util.List;
import java.util.Objects;

import org.jetbrains.annotations.Nullable;

import com.tacz.guns.api.item.IAmmo;
import com.tacz.guns.api.item.IAttachment;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.crafting.GunSmithTableRecipe;
import com.tacz.guns.init.ModBlocks;
import com.tacz.guns.init.ModRecipe;

import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/** Small helpers around TaCZ's items, recipes and blocks. */
public final class TaczCompat {

    /**
     * TaCZ's Ammo Storage keeps its ammo in an IItemHandler but never registers it as a capability, so hoppers,
     * funnels, chutes and Packagers can't reach it. Expose it on every side.
     */
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModBlocks.AMMO_STORAGE_BE.get(),
            (be, side) -> be.getItemHandler());
    }

    /**
     * What a TaCZ item is, e.g. "gun:tacz:glock_17" or "ammo:tacz:9mm". Every gun is the same item
     * (tacz:modern_kinetic_gun) told apart by its data, so items are compared by this key. Null for other items.
     */
    public static @Nullable String taczKey(ItemStack stack) {
        if (stack.isEmpty())
            return null;
        IGun gun = IGun.getIGunOrNull(stack);
        if (gun != null)
            return "gun:" + gun.getGunId(stack);
        IAmmo ammo = IAmmo.getIAmmoOrNull(stack);
        if (ammo != null)
            return "ammo:" + ammo.getAmmoId(stack);
        IAttachment attachment = IAttachment.getIAttachmentOrNull(stack);
        if (attachment != null)
            return "attachment:" + attachment.getAttachmentId(stack);
        return null;
    }

    /** True if both are the same TaCZ gun / ammo / attachment, or (for other items) the same item and data. */
    public static boolean sameKind(ItemStack a, ItemStack b) {
        String key = taczKey(a);
        if (key != null)
            return key.equals(taczKey(b));
        return ItemStack.isSameItemSameComponents(a, b);
    }

    /** Every Gun Smith Table recipe (from every loaded gun pack and data pack). */
    public static List<GunSmithTableRecipe> gunsmithRecipes(Level level) {
        return level.getRecipeManager().getAllRecipesFor(ModRecipe.GUN_SMITH_TABLE_CRAFTING.get()).stream()
            .map(RecipeHolder::value)
            .toList();
    }

    /** A recipe's result. TaCZ builds gun results lazily; build it now if that hasn't happened yet. */
    public static ItemStack output(GunSmithTableRecipe recipe, HolderLookup.Provider registries) {
        ItemStack output = recipe.getOutput();
        if (output == null) {
            recipe.init(registries);
            output = recipe.getOutput();
        }
        return Objects.requireNonNullElse(output, ItemStack.EMPTY);
    }

    private TaczCompat() {}
}
