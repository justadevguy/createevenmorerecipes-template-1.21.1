package com.more_recipes.even_more_recipes.ore_processing;

import javax.annotation.Nullable;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

/**
 * The metals the ore refining line handles. Recipes live in JSON (generated); this only drives registration and
 * the slurry colours. Modded metals are gated on {@code c:raw_materials/<id>}, like Create's own compat crushed ores.
 */
public enum OreMetal {
    IRON("iron", 0xD4A58A, false),
    COPPER("copper", 0xE0794F, false),
    GOLD("gold", 0xF5CF45, false),
    ZINC("zinc", 0xA9C4B0, false),
    NETHERITE("netherite", 0x6B4A45, false),
    TIN("tin", 0xC8D0D6, true),
    LEAD("lead", 0x6E7391, true),
    SILVER("silver", 0xD9E6EE, true),
    NICKEL("nickel", 0xD5CE9E, true),
    ALUMINUM("aluminum", 0xDDE1E4, true),
    URANIUM("uranium", 0x8CCB4A, true),
    OSMIUM("osmium", 0x9EB8D2, true);

    /** Dirty slurry is the clean colour mixed half and half with this mud brown. */
    private static final int MUD = 0x5B4A3A;

    public final String id;
    /** Clean slurry tint, opaque ARGB. */
    public final int cleanColor;
    /** Dirty slurry tint, opaque ARGB. */
    public final int dirtyColor;
    /** Pure slurry tint, opaque ARGB: the clean colour brightened toward white. */
    public final int pureColor;
    @Nullable
    public final TagKey<Item> requiredTag;

    OreMetal(String id, int rgb, boolean modded) {
        this.id = id;
        this.cleanColor = 0xFF000000 | rgb;
        this.dirtyColor = 0xFF000000 | mix(rgb, MUD);
        this.pureColor = 0xFF000000 | lighten(rgb, 0.35f);
        this.requiredTag = modded
            ? TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "raw_materials/" + id))
            : null;
    }

    /** Netherite slurries are leached in lava. */
    public boolean hot() {
        return this == NETHERITE;
    }

    /** True for a modded metal no loaded mod provides; its items and fluids are hidden from the creative tab and JEI. */
    public boolean hidden() {
        if (requiredTag == null)
            return false;
        return BuiltInRegistries.ITEM.getTag(requiredTag).map(set -> set.size() == 0).orElse(true);
    }

    private static int lighten(int rgb, float toWhite) {
        int r = ((rgb >> 16) & 0xFF), g = ((rgb >> 8) & 0xFF), b = (rgb & 0xFF);
        r += Math.round((255 - r) * toWhite);
        g += Math.round((255 - g) * toWhite);
        b += Math.round((255 - b) * toWhite);
        return (r << 16) | (g << 8) | b;
    }

    private static int mix(int a, int b) {
        int r = (((a >> 16) & 0xFF) + ((b >> 16) & 0xFF)) / 2;
        int g = (((a >> 8) & 0xFF) + ((b >> 8) & 0xFF)) / 2;
        int bl = ((a & 0xFF) + (b & 0xFF)) / 2;
        return (r << 16) | (g << 8) | bl;
    }
}
