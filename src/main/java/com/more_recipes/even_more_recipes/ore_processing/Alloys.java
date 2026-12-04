package com.more_recipes.even_more_recipes.ore_processing;

import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Alloy slurries: per {@link Alloy} a Slurry fluid ({@code <a>_slurry}) and a Crystal item ({@code <a>_crystal}),
 * plus Molten Bronze and Molten Steel (no molten Blazesteel or Electrum). Recipes are generated, see
 * {@code recipe/<type>/alloy/}. Loading the class (from {@code Refinery.init}) registers everything.
 */
public final class Alloys {
    private static final Map<Alloy, OreProcessing.Slurry> SLURRIES = new EnumMap<>(Alloy.class);
    private static final Map<Alloy, DeferredItem<Item>> CRYSTALS = new EnumMap<>(Alloy.class);

    public static final OreProcessing.Slurry MOLTEN_BRONZE = OreProcessing.molten("molten_bronze", 0xFFE0A257);
    public static final OreProcessing.Slurry MOLTEN_STEEL = OreProcessing.molten("molten_steel", 0xFFD9B58F);

    static {
        for (Alloy a : Alloy.values()) {
            Item.Properties props = a.hot ? new Item.Properties().fireResistant() : new Item.Properties();
            SLURRIES.put(a, OreProcessing.slurry(a.id + "_slurry", a.slurryColor, a.hot));
            CRYSTALS.put(a, CreateEvenMoreRecipes.ITEMS.registerSimpleItem(a.id + "_crystal", props));
        }
    }

    private Alloys() {}

    public static void init() {}

    public static OreProcessing.Slurry slurry(Alloy a) {
        return SLURRIES.get(a);
    }

    public static DeferredItem<Item> crystal(Alloy a) {
        return CRYSTALS.get(a);
    }

    /** Slurry fluids, for the client's tinted rendering. */
    public static Collection<OreProcessing.Slurry> slurries() {
        return SLURRIES.values();
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        for (Alloy a : Alloy.values())
            if (!a.hidden())
                items.add(crystal(a).toStack());
        return items;
    }

    public static Collection<ItemStack> hiddenItems() {
        List<ItemStack> items = new ArrayList<>();
        for (Alloy a : Alloy.values())
            if (a.hidden())
                items.add(crystal(a).toStack());
        return items;
    }

    public static Collection<FluidStack> hiddenFluids() {
        List<FluidStack> fluids = new ArrayList<>();
        for (Alloy a : Alloy.values())
            if (a.hidden()) {
                OreProcessing.Slurry s = slurry(a);
                fluids.add(new FluidStack(s.source().get(), FluidType.BUCKET_VOLUME));
                fluids.add(new FluidStack(s.flowing().get(), FluidType.BUCKET_VOLUME));
            }
        return fluids;
    }
}
