package com.more_recipes.even_more_recipes.workshop.sifter;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;

/** Table lines written by tools/tables/gen_meshes.py: never edit them by hand, add an entry to tools/tables/meshes_table.py instead. */
public final class GeneratedMeshes {

    public static final List<DeferredItem<Item>> ITEMS = new ArrayList<>();
    /** Mesh item id to its repair part. */
    public static final Map<ResourceLocation, ResourceLocation> REPAIRS = new LinkedHashMap<>();

    static {
        // <table>
        // </table>
    }

    private GeneratedMeshes() {}

    private static void mesh(String id, int uses, String repair, boolean fireproof) {
        Item.Properties properties = new Item.Properties().durability(uses);
        ITEMS.add(CreateEvenMoreRecipes.ITEMS.registerItem(id, MeshItem::new,
            fireproof ? properties.fireResistant() : properties));
        REPAIRS.put(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, id), ResourceLocation.parse(repair));
    }

    /** Loading the class registers the meshes; called by {@link Sifters#init}. */
    static void init() {}
}
