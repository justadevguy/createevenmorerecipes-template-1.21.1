package com.more_recipes.even_more_recipes.ore_processing;

import java.util.List;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

/**
 * The gems that have their own line (see {@link Gems}): ore block -> chunk -> grit -> slurry -> rough gem -> gem.
 * Recipes are generated JSON (tools/gen_ore_recipes.py, {@code recipe/<type>/gem/}); this drives registration and
 * colours. The ore blocks and byproducts here mirror the generator's table.
 */
public enum Gem {
    DIAMOND("diamond", "minecraft:diamond", 1, 0x5FE8DA,
        new OreBlock("diamond_ore", "minecraft:cobblestone"),
        new OreBlock("deepslate_diamond_ore", "minecraft:cobbled_deepslate")),
    EMERALD("emerald", "minecraft:emerald", 1, 0x17DD62,
        new OreBlock("emerald_ore", "minecraft:cobblestone"),
        new OreBlock("deepslate_emerald_ore", "minecraft:cobbled_deepslate")),
    LAPIS("lapis", "minecraft:lapis_lazuli", 6, 0x345EC3,
        new OreBlock("lapis_ore", "minecraft:cobblestone"),
        new OreBlock("deepslate_lapis_ore", "minecraft:cobbled_deepslate")),
    REDSTONE("redstone", "minecraft:redstone", 4, 0xC81818,
        new OreBlock("redstone_ore", "minecraft:cobblestone"),
        new OreBlock("deepslate_redstone_ore", "minecraft:cobbled_deepslate")),
    QUARTZ("quartz", "minecraft:quartz", 1, 0xE4DCCB,
        new OreBlock("nether_quartz_ore", "minecraft:netherrack")),
    AMETHYST("amethyst", "minecraft:amethyst_shard", 4, 0x9C6FD6,
        new OreBlock("amethyst_cluster", null));

    /** A vanilla ore block the Mechanical Saw cuts, and the stone it leaves (null: none). */
    public record OreBlock(String id, String stone) {}

    public final String id;
    /** The finished gem item, e.g. {@code minecraft:diamond}. */
    public final ResourceLocation gem;
    /** Gems per Rough Gem when polished (a Flawless Rough Gem gives three times as many). */
    public final int polish;
    /** Slurry tint, opaque ARGB. */
    public final int slurryColor;
    public final List<OreBlock> oreBlocks;

    Gem(String id, String gem, int polish, int rgb, OreBlock... oreBlocks) {
        this.id = id;
        this.gem = ResourceLocation.parse(gem);
        this.polish = polish;
        this.slurryColor = 0xFF000000 | rgb;
        this.oreBlocks = List.of(oreBlocks);
    }

    /** The finished gem item. */
    public Item gemItem() {
        return BuiltInRegistries.ITEM.get(gem);
    }
}
