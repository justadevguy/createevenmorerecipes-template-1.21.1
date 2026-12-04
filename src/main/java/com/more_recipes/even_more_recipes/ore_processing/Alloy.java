package com.more_recipes.even_more_recipes.ore_processing;

import java.util.List;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

/**
 * The alloys that have their own slurry route (see {@link Alloys}). Recipes are generated JSON; this drives
 * registration, colours and hiding. Electrum needs a loaded mod that provides both electrum and silver.
 */
public enum Alloy {
    BRONZE("bronze", 0xC98A4B, false, List.of()),
    STEEL("steel", 0x8C939C, false, List.of()),
    ELECTRUM("electrum", 0xE6D27A, false, List.of("c:ingots/electrum", "c:raw_materials/silver")),
    /** Blazesteel is only ever made through Bulk Fluxing (Ultra heat); its slurry is hot. */
    BLAZESTEEL("blazesteel", 0x9A4126, true, List.of());

    public final String id;
    /** Slurry tint, opaque ARGB. */
    public final int slurryColor;
    /** Hot alloys are fire resistant and their slurry is hot. */
    public final boolean hot;
    private final List<TagKey<Item>> requiredTags;

    Alloy(String id, int rgb, boolean hot, List<String> requiredTags) {
        this.id = id;
        this.slurryColor = 0xFF000000 | rgb;
        this.hot = hot;
        this.requiredTags = requiredTags.stream()
            .map(t -> TagKey.create(Registries.ITEM, ResourceLocation.parse(t)))
            .toList();
    }

    /** True when a tag this alloy needs is empty (no mod provides it); its items and fluids are then hidden. */
    public boolean hidden() {
        for (TagKey<Item> tag : requiredTags)
            if (BuiltInRegistries.ITEM.getTag(tag).map(set -> set.size() == 0).orElse(true))
                return true;
        return false;
    }
}
