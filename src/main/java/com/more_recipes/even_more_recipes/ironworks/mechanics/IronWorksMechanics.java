package com.more_recipes.even_more_recipes.ironworks.mechanics;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.foundation.item.ItemDescription;
import com.simibubi.create.foundation.item.TooltipModifier;

import net.createmod.catnip.lang.FontHelper.Palette;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Registration for Iron Works I15 Mechanics: Cast Iron Welder.
 */
public final class IronWorksMechanics {

    private IronWorksMechanics() {}

    public static final DeferredItem<CastIronWelderItem> CAST_IRON_WELDER =
        CreateEvenMoreRecipes.ITEMS.register("cast_iron_welder",
            () -> new CastIronWelderItem(new Item.Properties()));

    public static void init() {
        // Class-loading triggers static DeferredRegister registrations
    }

    public static void commonSetup() {
        TooltipModifier.REGISTRY.register(CAST_IRON_WELDER.get(),
            new ItemDescription.Modifier(CAST_IRON_WELDER.get(), Palette.STANDARD_CREATE));
    }

    public static List<ItemStack> tabItems() {
        return List.of(new ItemStack(CAST_IRON_WELDER.get()));
    }
}
