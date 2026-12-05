package com.more_recipes.even_more_recipes.ore_processing;

import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * The gem line: per {@link Gem} an Ore Chunk ({@code <g>_ore_chunk}), Grit ({@code <g>_grit}), Rough Gem
 * ({@code rough_<g>}), Flawless Rough Gem ({@code flawless_rough_<g>}) and a Slurry fluid ({@code <g>_slurry}).
 * Recipes are generated, see {@code recipe/<type>/gem/}. Nothing turns a rough or finished gem back into chunks, grit
 * or slurry. Loading the class (from {@code Refinery.init}) registers everything.
 */
public final class Gems {
    private static final Map<Gem, DeferredItem<Item>> CHUNKS = new EnumMap<>(Gem.class);
    private static final Map<Gem, DeferredItem<Item>> GRITS = new EnumMap<>(Gem.class);
    private static final Map<Gem, DeferredItem<Item>> CONCENTRATES = new EnumMap<>(Gem.class);
    private static final Map<Gem, DeferredItem<Item>> ROUGH = new EnumMap<>(Gem.class);
    private static final Map<Gem, DeferredItem<Item>> FLAWLESS = new EnumMap<>(Gem.class);
    private static final Map<Gem, OreProcessing.Slurry> SLURRIES = new EnumMap<>(Gem.class);

    static {
        for (Gem g : Gem.values()) {
            CHUNKS.put(g, CreateEvenMoreRecipes.ITEMS.registerSimpleItem(g.id + "_ore_chunk"));
            GRITS.put(g, CreateEvenMoreRecipes.ITEMS.registerSimpleItem(g.id + "_grit"));
            CONCENTRATES.put(g, CreateEvenMoreRecipes.ITEMS.registerSimpleItem(g.id + "_concentrate"));
            ROUGH.put(g, CreateEvenMoreRecipes.ITEMS.registerSimpleItem("rough_" + g.id));
            FLAWLESS.put(g, CreateEvenMoreRecipes.ITEMS.registerSimpleItem("flawless_rough_" + g.id));
            SLURRIES.put(g, OreProcessing.slurry(g.id + "_slurry", g.slurryColor, false));
        }
    }

    private Gems() {}

    public static void init() {}

    public static DeferredItem<Item> chunk(Gem g) {
        return CHUNKS.get(g);
    }

    public static DeferredItem<Item> grit(Gem g) {
        return GRITS.get(g);
    }

    public static DeferredItem<Item> concentrate(Gem g) {
        return CONCENTRATES.get(g);
    }

    public static DeferredItem<Item> rough(Gem g) {
        return ROUGH.get(g);
    }

    public static DeferredItem<Item> flawless(Gem g) {
        return FLAWLESS.get(g);
    }

    public static OreProcessing.Slurry slurry(Gem g) {
        return SLURRIES.get(g);
    }

    /** Slurry fluids, for the client's tinted rendering. */
    public static Collection<OreProcessing.Slurry> slurries() {
        return SLURRIES.values();
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        for (Gem g : Gem.values()) {
            items.add(chunk(g).toStack());
            items.add(grit(g).toStack());
            items.add(concentrate(g).toStack());
            items.add(rough(g).toStack());
            items.add(flawless(g).toStack());
        }
        return items;
    }
}
